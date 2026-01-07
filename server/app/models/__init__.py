"""
Database models initialization
"""
from flask_sqlalchemy import SQLAlchemy

db = SQLAlchemy()

from app.models.user import User
from app.models.word import Word
from app.models.learning_progress import LearningProgress
from app.models.word_category import WordCategory
from app.models.word_category_relation import WordCategoryRelation
from app.models.study_session import StudySession
