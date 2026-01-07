"""
Users routes - placeholder for now
"""
from flask import jsonify
from app.api.users import users_bp


@users_bp.route('/profile', methods=['GET'])
def get_profile():
    """Get user profile - placeholder"""
    return jsonify({
        'success': True,
        'message': '用户API开发中...',
        'data': {}
    })


@users_bp.route('/statistics', methods=['GET'])
def get_statistics():
    """Get learning statistics - placeholder"""
    return jsonify({
        'success': True,
        'message': '学习统计功能开发中...'
    })
