"""SQLAlchemy engine, session factory and the FastAPI session dependency.

NOTE: we deliberately never call Base.metadata.create_all(). The tables already
exist in PostgreSQL; the models only *map* onto them.
"""
from collections.abc import Iterator

from sqlalchemy import create_engine
from sqlalchemy.orm import DeclarativeBase, Session, sessionmaker

from app.core.config import get_settings


class Base(DeclarativeBase):
    pass


# pool_pre_ping drops dead connections (e.g. after PostgreSQL restarts).
engine = create_engine(get_settings().sqlalchemy_url, pool_pre_ping=True)
SessionLocal = sessionmaker(bind=engine, autoflush=False, expire_on_commit=False)


def get_db() -> Iterator[Session]:
    """One session per request. Routes/services call commit() explicitly;
    anything left uncommitted (or any exception) is rolled back."""
    db = SessionLocal()
    try:
        yield db
    except Exception:
        db.rollback()
        raise
    finally:
        db.close()
