"""
Words routes - placeholder for now
"""
from flask import jsonify
from app.api.words import words_bp


@words_bp.route('/', methods=['GET'])
def get_words():
    """Get all words - placeholder"""
    return jsonify({
        'success': True,
        'message': '单词API开发中...',
        'data': {'words': []}
    })


@words_bp.route('/', methods=['POST'])
def add_word():
    """Add a new word - placeholder"""
    return jsonify({
        'success': True,
        'message': '添加单词功能开发中...'
    })
