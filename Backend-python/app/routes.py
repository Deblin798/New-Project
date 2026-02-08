import os
from fastapi import APIRouter, HTTPException, Query, Request
from fastapi.responses import RedirectResponse
import httpx
from dotenv import load_dotenv
from app.database import get_db_connection, release_db_connection
from app.auth import verify_password, get_password_hash, create_access_token, decode_token
from app.schemas import SignUpRequest, SignInRequest, AuthResponse, GoogleAuthResponse, UserResponse, MeResponse

load_dotenv()

router = APIRouter(prefix="/api/auth", tags=["auth"])

@router.post("/signup", response_model=AuthResponse)
async def signup(request: SignUpRequest):
    conn = get_db_connection()
    try:
        cur = conn.cursor()
        
        # Check if user exists
        cur.execute("SELECT id FROM users WHERE email = %s", (request.email,))
        if cur.fetchone():
            raise HTTPException(status_code=400, detail="User already exists")
        
        # Hash password
        password_hash = get_password_hash(request.password)
        
        # Insert user
        cur.execute(
            "INSERT INTO users (email, password_hash) VALUES (%s, %s) RETURNING id, email, created_at",
            (request.email, password_hash)
        )
        user = cur.fetchone()
        conn.commit()
        
        # Generate token
        token = create_access_token(data={"userId": user[0], "email": user[1]})
        
        return AuthResponse(
            token=token,
            user=UserResponse(
                id=user[0],
                email=user[1],
                created_at=user[2]
            )
        )
    except HTTPException:
        raise
    except Exception as e:
        conn.rollback()
        raise HTTPException(status_code=500, detail=str(e))
    finally:
        cur.close()
        release_db_connection(conn)

@router.post("/signin", response_model=AuthResponse)
async def signin(request: SignInRequest):
    conn = get_db_connection()
    try:
        cur = conn.cursor()
        
        # Find user
        cur.execute(
            "SELECT id, email, password_hash, created_at FROM users WHERE email = %s",
            (request.email,)
        )
        user = cur.fetchone()
        
        if not user:
            raise HTTPException(status_code=401, detail="Invalid credentials")
        
        # Check password
        if not user[2]:
            raise HTTPException(status_code=401, detail="Please sign in with Google")
        
        if not verify_password(request.password, user[2]):
            raise HTTPException(status_code=401, detail="Invalid credentials")
        
        # Generate token
        token = create_access_token(data={"userId": user[0], "email": user[1]})
        
        return AuthResponse(
            token=token,
            user=UserResponse(
                id=user[0],
                email=user[1],
                created_at=user[3]
            )
        )
    except HTTPException:
        raise
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))
    finally:
        cur.close()
        release_db_connection(conn)

@router.get("/google", response_model=GoogleAuthResponse)
async def google_auth():
    google_auth_url = "https://accounts.google.com/o/oauth2/v2/auth"
    params = {
        "client_id": os.getenv('GOOGLE_CLIENT_ID'),
        "redirect_uri": os.getenv('GOOGLE_REDIRECT_URI'),
        "response_type": "code",
        "scope": "openid email profile",
        "access_type": "offline",
        "prompt": "consent"
    }
    
    url = f"{google_auth_url}?{'&'.join([f'{k}={v}' for k, v in params.items()])}"
    return GoogleAuthResponse(url=url)

@router.get("/google/callback")
async def google_callback(code: str = Query(None)):
    frontend_url = os.getenv('FRONTEND_URL')
    
    if not code:
        return RedirectResponse(url=f"{frontend_url}/auth?error=no_code")
    
    conn = get_db_connection()
    try:
        # Exchange code for tokens
        async with httpx.AsyncClient() as client:
            token_response = await client.post(
                "https://oauth2.googleapis.com/token",
                data={
                    "code": code,
                    "client_id": os.getenv('GOOGLE_CLIENT_ID'),
                    "client_secret": os.getenv('GOOGLE_CLIENT_SECRET'),
                    "redirect_uri": os.getenv('GOOGLE_REDIRECT_URI'),
                    "grant_type": "authorization_code"
                }
            )
            token_data = token_response.json()
            access_token = token_data.get('access_token')
            
            # Get user info
            user_info_response = await client.get(
                "https://www.googleapis.com/oauth2/v2/userinfo",
                headers={"Authorization": f"Bearer {access_token}"}
            )
            user_info = user_info_response.json()
        
        google_id = user_info.get('id')
        email = user_info.get('email')
        name = user_info.get('name')
        picture = user_info.get('picture')
        
        cur = conn.cursor()
        
        # Check if user exists
        cur.execute("SELECT id, email, created_at FROM users WHERE google_id = %s", (google_id,))
        user = cur.fetchone()
        
        if not user:
            # Create new user or update existing
            cur.execute(
                """INSERT INTO users (email, google_id, name, picture) 
                   VALUES (%s, %s, %s, %s) 
                   ON CONFLICT (email) DO UPDATE 
                   SET google_id = %s, name = %s, picture = %s 
                   RETURNING id, email, created_at""",
                (email, google_id, name, picture, google_id, name, picture)
            )
            user = cur.fetchone()
            conn.commit()
        
        # Generate token
        token = create_access_token(data={"userId": user[0], "email": user[1]})
        
        cur.close()
        return RedirectResponse(url=f"{frontend_url}/?token={token}")
    except Exception as e:
        conn.rollback()
        return RedirectResponse(url=f"{frontend_url}/auth?error=oauth_failed")
    finally:
        release_db_connection(conn)

@router.get("/me", response_model=MeResponse)
async def get_me(request: Request):
    auth_header = request.headers.get('Authorization')
    
    if not auth_header or not auth_header.startswith('Bearer '):
        raise HTTPException(status_code=401, detail="No token provided")
    
    token = auth_header.split(' ')[1]
    
    try:
        payload = decode_token(token)
        user_id = payload.get('userId')
    except:
        raise HTTPException(status_code=401, detail="Invalid token")
    
    conn = get_db_connection()
    try:
        cur = conn.cursor()
        cur.execute(
            "SELECT id, email, name, picture, created_at FROM users WHERE id = %s",
            (user_id,)
        )
        user = cur.fetchone()
        
        if not user:
            raise HTTPException(status_code=404, detail="User not found")
        
        return MeResponse(
            user=UserResponse(
                id=user[0],
                email=user[1],
                name=user[2],
                picture=user[3],
                created_at=user[4]
            )
        )
    finally:
        cur.close()
        release_db_connection(conn)
