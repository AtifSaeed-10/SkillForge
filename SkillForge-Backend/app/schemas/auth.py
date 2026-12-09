import re

from pydantic import BaseModel, EmailStr, Field, field_validator

_USERNAME_RE = re.compile(r"^[A-Za-z0-9_.]{3,30}$")


def _strong_enough(pw: str) -> str:
    if not (re.search(r"[A-Za-z]", pw) and re.search(r"\d", pw)):
        raise ValueError("Password must contain at least one letter and one number")
    return pw


class RegisterRequest(BaseModel):
    full_name: str = Field(min_length=1, max_length=100)
    username: str
    email: EmailStr
    password: str = Field(min_length=8, max_length=128)

    @field_validator("full_name")
    @classmethod
    def _strip_name(cls, v: str) -> str:
        v = v.strip()
        if not v:
            raise ValueError("full_name must not be blank")
        return v

    @field_validator("username")
    @classmethod
    def _check_username(cls, v: str) -> str:
        v = v.strip()
        if not _USERNAME_RE.match(v):
            raise ValueError("Username must be 3-30 characters: letters, numbers, underscore or dot")
        return v

    @field_validator("password")
    @classmethod
    def _check_password(cls, v: str) -> str:
        return _strong_enough(v)


class LoginRequest(BaseModel):
    identifier: str = Field(min_length=1, max_length=255, description="Email address or username")
    password: str = Field(min_length=1, max_length=128)


class AuthResponse(BaseModel):
    """Returned by register and login. Matches what the Android `User` + session need."""
    access_token: str
    token_type: str = "bearer"
    user_id: int
    full_name: str
    username: str
    email: str


class ForgotPasswordRequest(BaseModel):
    email: EmailStr


class ResetPasswordRequest(BaseModel):
    token: str = Field(min_length=10)
    new_password: str = Field(min_length=8, max_length=128)

    @field_validator("new_password")
    @classmethod
    def _check_password(cls, v: str) -> str:
        return _strong_enough(v)


class MessageResponse(BaseModel):
    message: str
