import { useState, useEffect } from "react";
import { apiClient, User } from "@/lib/api";

interface Session {
  user: User;
}

export function useAuth() {
  const [user, setUser] = useState<User | null>(null);
  const [session, setSession] = useState<Session | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const initAuth = async () => {
      const token = localStorage.getItem('token');
      
      if (token) {
        try {
          const { user: currentUser } = await apiClient.getCurrentUser();
          setUser(currentUser);
          setSession({ user: currentUser });
        } catch (error) {
          console.error('Failed to get user:', error);
          localStorage.removeItem('token');
        }
      }
      
      setLoading(false);
    };

    initAuth();
  }, []);

  const signOut = async () => {
    localStorage.removeItem('token');
    setUser(null);
    setSession(null);
  };

  return { user, session, loading, signOut };
}
