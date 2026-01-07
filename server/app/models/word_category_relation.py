"""
Word Category Relation model - Many-to-Many relationship between words and categories
"""
from datetime import datetime
from app.models import db


class WordCategoryRelation(db.Model):
    """Word Category Relation table - implements many-to-many relationship"""
    __tablename__ = 'word_category_relations'

    id = db.Column(db.Integer, primary_key=True)
    word_id = db.Column(db.Integer, db.ForeignKey('words.id', ondelete='CASCADE'), nullable=False, index=True)
    category_id = db.Column(db.Integer, db.ForeignKey('word_categories.id', ondelete='CASCADE'), nullable=False, index=True)
    created_at = db.Column(db.DateTime, default=datetime.utcnow)

    # Unique constraint: each word can only be linked to a category once
    __table_args__ = (
        db.UniqueConstraint('word_id', 'category_id', name='unique_word_category'),
        db.Index('idx_word_category_word', 'word_id'),
        db.Index('idx_word_category_category', 'category_id'),
    )

    def to_dict(self):
        """Convert to dictionary"""
        return {
            'id': self.id,
            'word_id': self.word_id,
            'category_id': self.category_id,
            'created_at': self.created_at.isoformat() if self.created_at else None
        }

    def __repr__(self):
        return f'<WordCategoryRelation word_id={self.word_id} category_id={self.category_id}>'
