from pydantic import BaseModel, EmailStr
from typing import Optional
from datetime import datetime

class SignUpRequest(BaseModel):
    email: EmailStr
    password: str

    class Config:
        json_schema_extra = {
            "example": {
                "email": "user@example.com",
                "password": "password123"
            }
        }

class SignInRequest(BaseModel):
    email: EmailStr
    password: str

class UserResponse(BaseModel):
    id: int
    email: str
    name: Optional[str] = None
    picture: Optional[str] = None
    created_at: datetime

class AuthResponse(BaseModel):
    token: str
    user: UserResponse

class GoogleAuthResponse(BaseModel):
    url: str

class MeResponse(BaseModel):
    user: UserResponse
