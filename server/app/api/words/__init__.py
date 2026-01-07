"""
Words API blueprint
"""
from flask import Blueprint

words_bp = Blueprint('words', __name__)

from app.api.words import routes
