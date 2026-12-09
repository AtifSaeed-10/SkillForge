"""Application settings, loaded from environment variables / the .env file.

Nothing secret is hardcoded here. Missing required values make the app fail
fast at startup with a clear message instead of failing later at runtime.
"""
from functools import lru_cache

from pydantic import Field, field_validator
from pydantic_settings import BaseSettings, SettingsConfigDict
from sqlalchemy.engine import URL


class Settings(BaseSettings):
    model_config = SettingsConfigDict(env_file=".env", env_file_encoding="utf-8", extra="ignore")

    # --- General -----------------------------------------------------------
    app_env: str = "development"  # "development" | "production"

    # --- Database ----------------------------------------------------------
    # Either give a full DATABASE_URL, or the separate DB_* parts below
    # (the parts form is safer when the password contains special characters).
    database_url: str | None = None
    db_host: str = "localhost"
    db_port: int = 5432
    db_name: str = "skillforge_db"
    db_user: str = "postgres"
    db_password: str | None = None

    # --- JWT ---------------------------------------------------------------
    jwt_secret_key: str = Field(min_length=32)
    jwt_algorithm: str = "HS256"
    access_token_expire_minutes: int = 60 * 24  # 24 hours
    password_reset_expire_minutes: int = 30

    # --- CORS --------------------------------------------------------------
    cors_origins: str = "http://localhost:3000,http://127.0.0.1:3000"

    # --- Email (optional). If SMTP_HOST is empty, no email is ever sent. ----
    smtp_host: str | None = None
    smtp_port: int = 587
    smtp_username: str | None = None
    smtp_password: str | None = None
    smtp_from: str | None = None
    smtp_use_tls: bool = True
    # Text placed in the reset email, e.g. a deep link your Android app handles.
    password_reset_url_template: str = "skillforge://reset-password?token={token}"

    @field_validator("app_env")
    @classmethod
    def _normalise_env(cls, v: str) -> str:
        return v.strip().lower()

    @property
    def is_production(self) -> bool:
        return self.app_env == "production"

    @property
    def smtp_configured(self) -> bool:
        return bool(self.smtp_host and self.smtp_from)

    @property
    def cors_origin_list(self) -> list[str]:
        return [o.strip() for o in self.cors_origins.split(",") if o.strip()]

    @property
    def sqlalchemy_url(self) -> str | URL:
        if self.database_url:
            return self.database_url
        if not self.db_password:
            raise RuntimeError(
                "Database is not configured: set DATABASE_URL, or DB_PASSWORD "
                "(plus DB_HOST/DB_PORT/DB_NAME/DB_USER) in your .env file."
            )
        return URL.create(
            "postgresql+psycopg2",
            username=self.db_user,
            password=self.db_password,
            host=self.db_host,
            port=self.db_port,
            database=self.db_name,
        )


@lru_cache
def get_settings() -> Settings:
    return Settings()
