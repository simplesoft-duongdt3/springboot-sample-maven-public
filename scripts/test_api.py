#!/usr/bin/env python3
"""
Todo API Test Script
====================
Script để test tất cả API endpoints của Todo Service.
Kết quả được lưu vào thư mục scripts/logs với timestamp.

Usage:
    python test_api.py
    
Requirements:
    pip install requests
"""

import requests
import json
import sys
import os
from datetime import datetime
from pathlib import Path

# Configuration
BASE_URL = "http://localhost:8080"
API_URL = f"{BASE_URL}/api/todos"

# Log directory
SCRIPT_DIR = Path(__file__).parent
LOG_DIR = SCRIPT_DIR / "logs"
LOG_DIR.mkdir(exist_ok=True)

# Colors for terminal output
class Colors:
    GREEN = '\033[92m'
    RED = '\033[91m'
    YELLOW = '\033[93m'
    BLUE = '\033[94m'
    RESET = '\033[0m'
    BOLD = '\033[1m'

class TestLogger:
    """Logger that writes to both console and file"""
    
    def __init__(self):
        timestamp = datetime.now().strftime('%Y%m%d_%H%M%S')
        self.log_file = LOG_DIR / f"test_results_{timestamp}.log"
        self.file_handle = open(self.log_file, 'w', encoding='utf-8')
        self.results = []
        
    def log(self, message, color=""):
        # Console output with color
        if color:
            print(f"{color}{message}{Colors.RESET}")
        else:
            print(message)
        # File output without color
        clean_message = message.replace(Colors.GREEN, "").replace(Colors.RED, "") \
                              .replace(Colors.YELLOW, "").replace(Colors.BLUE, "") \
                              .replace(Colors.BOLD, "").replace(Colors.RESET, "")
        self.file_handle.write(clean_message + "\n")
        self.file_handle.flush()
    
    def success(self, message):
        self.log(f"✅ {message}", Colors.GREEN)
        self.results.append(("PASS", message))
    
    def error(self, message):
        self.log(f"❌ {message}", Colors.RED)
        self.results.append(("FAIL", message))
    
    def info(self, message):
        self.log(f"ℹ️  {message}", Colors.BLUE)
    
    def header(self, message):
        header_line = "=" * 60
        self.log(f"\n{header_line}")
        self.log(f"  {message}")
        self.log(header_line)
    
    def close(self):
        self.file_handle.close()
        return self.log_file

# Global logger instance
logger = None

def test_health_check():
    """Test health check endpoint"""
    logger.header("Testing Health Check")
    try:
        response = requests.get(f"{BASE_URL}/actuator/health", timeout=10)
        if response.status_code == 200:
            data = response.json()
            logger.success(f"Health Check: {data.get('status', 'OK')}")
            return True
        else:
            logger.error(f"Health Check failed: {response.status_code}")
            return False
    except Exception as e:
        logger.error(f"Health Check error: {e}")
        return False

def test_swagger_ui():
    """Test Swagger UI availability"""
    logger.header("Testing Swagger UI")
    try:
        response = requests.get(f"{BASE_URL}/swagger-ui.html", timeout=10, allow_redirects=True)
        if response.status_code == 200:
            logger.success("Swagger UI is accessible")
            logger.info(f"URL: {BASE_URL}/swagger-ui.html")
            return True
        else:
            logger.error(f"Swagger UI not accessible: {response.status_code}")
            return False
    except Exception as e:
        logger.error(f"Swagger UI error: {e}")
        return False

def test_get_all_todos():
    """GET /api/todos - Get all todos (wrapped in ApiResponse)"""
    logger.header("Testing GET /api/todos")
    try:
        response = requests.get(API_URL, timeout=10)
        if response.status_code == 200:
            api_response = response.json()
            # Extract data from ApiResponse wrapper
            todos = api_response.get('data', [])
            logger.success(f"Retrieved {len(todos)} todos")
            for todo in todos[:3]:
                logger.log(f"   - [{todo.get('id')}] {todo.get('title')} (completed: {todo.get('completed')})")
            if len(todos) > 3:
                logger.log(f"   ... and {len(todos) - 3} more")
            return True
        else:
            logger.error(f"Failed: {response.status_code}")
            return False
    except Exception as e:
        logger.error(f"Error: {e}")
        return False

def test_create_todo():
    """POST /api/todos - Create new todo (wrapped in ApiResponse)"""
    logger.header("Testing POST /api/todos")
    
    new_todo = {
        "title": f"Test Todo - {datetime.now().strftime('%H:%M:%S')}",
        "description": "Created by test script",
        "priority": "HIGH"
    }
    
    try:
        response = requests.post(
            API_URL,
            json=new_todo,
            headers={"Content-Type": "application/json"},
            timeout=10
        )
        if response.status_code == 201:
            api_response = response.json()
            created = api_response.get('data', {})
            logger.success(f"Created todo with ID: {created.get('id')}")
            logger.info(f"Title: {created.get('title')}")
            logger.info(f"Priority: {created.get('priority')}")
            return created.get('id')
        else:
            logger.error(f"Failed: {response.status_code} - {response.text}")
            return None
    except Exception as e:
        logger.error(f"Error: {e}")
        return None

def test_get_todo_by_id(todo_id):
    """GET /api/todos/{id} - Get todo by ID (wrapped in ApiResponse)"""
    logger.header(f"Testing GET /api/todos/{todo_id}")
    try:
        response = requests.get(f"{API_URL}/{todo_id}", timeout=10)
        if response.status_code == 200:
            api_response = response.json()
            todo = api_response.get('data', {})
            logger.success(f"Retrieved todo: {todo.get('title')}")
            return True
        else:
            logger.error(f"Failed: {response.status_code}")
            return False
    except Exception as e:
        logger.error(f"Error: {e}")
        return False

def test_update_todo(todo_id):
    """PUT /api/todos/{id} - Update todo"""
    logger.header(f"Testing PUT /api/todos/{todo_id}")
    
    updated_data = {
        "title": "Updated Todo Title",
        "description": "Updated by test script",
        "completed": True,
        "priority": "LOW"
    }
    
    try:
        response = requests.put(
            f"{API_URL}/{todo_id}",
            json=updated_data,
            headers={"Content-Type": "application/json"},
            timeout=10
        )
        if response.status_code == 200:
            api_response = response.json()
            updated = api_response.get('data', {})
            logger.success(f"Updated todo: {updated.get('title')}")
            logger.info(f"Completed: {updated.get('completed')}")
            return True
        else:
            logger.error(f"Failed: {response.status_code}")
            return False
    except Exception as e:
        logger.error(f"Error: {e}")
        return False

def test_toggle_completed(todo_id):
    """PATCH /api/todos/{id}/toggle - Toggle completed status (wrapped in ApiResponse)"""
    logger.header(f"Testing PATCH /api/todos/{todo_id}/toggle")
    try:
        response = requests.patch(f"{API_URL}/{todo_id}/toggle", timeout=10)
        if response.status_code == 200:
            api_response = response.json()
            todo = api_response.get('data', {})
            logger.success(f"Toggled completed to: {todo.get('completed')}")
            return True
        else:
            logger.error(f"Failed: {response.status_code}")
            return False
    except Exception as e:
        logger.error(f"Error: {e}")
        return False

def test_filter_by_completed():
    """GET /api/todos/filter/completed - Filter by completed status (wrapped in ApiResponse)"""
    logger.header("Testing GET /api/todos/filter/completed?completed=true")
    try:
        response = requests.get(f"{API_URL}/filter/completed", params={"completed": "true"}, timeout=10)
        if response.status_code == 200:
            api_response = response.json()
            todos = api_response.get('data', [])
            logger.success(f"Found {len(todos)} completed todos")
            return True
        else:
            logger.error(f"Failed: {response.status_code}")
            return False
    except Exception as e:
        logger.error(f"Error: {e}")
        return False

def test_filter_by_priority():
    """GET /api/todos/filter/priority - Filter by priority (wrapped in ApiResponse)"""
    logger.header("Testing GET /api/todos/filter/priority?priority=HIGH")
    try:
        response = requests.get(f"{API_URL}/filter/priority", params={"priority": "HIGH"}, timeout=10)
        if response.status_code == 200:
            api_response = response.json()
            todos = api_response.get('data', [])
            logger.success(f"Found {len(todos)} HIGH priority todos")
            return True
        else:
            logger.error(f"Failed: {response.status_code}")
            return False
    except Exception as e:
        logger.error(f"Error: {e}")
        return False

def test_search_todos():
    """GET /api/todos/search - Search todos by keyword (wrapped in ApiResponse)"""
    logger.header("Testing GET /api/todos/search?keyword=test")
    try:
        response = requests.get(f"{API_URL}/search", params={"keyword": "test"}, timeout=10)
        if response.status_code == 200:
            api_response = response.json()
            todos = api_response.get('data', [])
            logger.success(f"Found {len(todos)} todos matching 'test'")
            return True
        else:
            logger.error(f"Failed: {response.status_code}")
            return False
    except Exception as e:
        logger.error(f"Error: {e}")
        return False

def test_filter_api_basic():
    """POST /api/todos/filter - Basic filter with paging"""
    logger.header("Testing POST /api/todos/filter (Basic paging)")
    
    filter_request = {
        "page": 0,
        "size": 5,
        "sortBy": "createdAt",
        "sortDirection": "DESC"
    }
    
    try:
        response = requests.post(
            f"{API_URL}/filter",
            json=filter_request,
            headers={"Content-Type": "application/json"},
            timeout=10
        )
        if response.status_code == 200:
            data = response.json()
            logger.success(f"Filter returned page with {len(data.get('content', []))} items")
            logger.info(f"Total elements: {data.get('totalElements', 0)}")
            logger.info(f"Total pages: {data.get('totalPages', 0)}")
            return True
        else:
            logger.error(f"Failed: {response.status_code} - {response.text}")
            return False
    except Exception as e:
        logger.error(f"Error: {e}")
        return False

def test_filter_api_with_conditions():
    """POST /api/todos/filter - Filter with conditions"""
    logger.header("Testing POST /api/todos/filter (with priority=HIGH)")
    
    filter_request = {
        "priority": "HIGH",
        "completed": False,
        "page": 0,
        "size": 10,
        "sortBy": "createdAt",
        "sortDirection": "DESC"
    }
    
    try:
        response = requests.post(
            f"{API_URL}/filter",
            json=filter_request,
            headers={"Content-Type": "application/json"},
            timeout=10
        )
        if response.status_code == 200:
            api_response = response.json()
            data = api_response.get('data', {})
            content = data.get('content', [])
            logger.success(f"Filter (priority=HIGH) returned {len(content)} items")
            # Verify all items have HIGH priority
            all_high = all(item.get('priority') == 'HIGH' for item in content)
            if all_high:
                logger.info("All items have HIGH priority ✓")
            return True
        else:
            logger.error(f"Failed: {response.status_code}")
            return False
    except Exception as e:
        logger.error(f"Error: {e}")
        return False

def test_filter_api_title_search():
    """POST /api/todos/filter - Filter with title search"""
    logger.header("Testing POST /api/todos/filter (title LIKE 'Spring')")
    
    filter_request = {
        "title": "Spring",
        "page": 0,
        "size": 10
    }
    
    try:
        response = requests.post(
            f"{API_URL}/filter",
            json=filter_request,
            headers={"Content-Type": "application/json"},
            timeout=10
        )
        if response.status_code == 200:
            api_response = response.json()
            data = api_response.get('data', {})
            content = data.get('content', [])
            logger.success(f"Filter (title LIKE 'Spring') returned {len(content)} items")
            return True
        else:
            logger.error(f"Failed: {response.status_code}")
            return False
    except Exception as e:
        logger.error(f"Error: {e}")
        return False

def test_delete_todo(todo_id):
    """DELETE /api/todos/{id} - Delete todo (wrapped in ApiResponse)"""
    logger.header(f"Testing DELETE /api/todos/{todo_id}")
    try:
        response = requests.delete(f"{API_URL}/{todo_id}", timeout=10)
        # Controller returns 200 OK with formatted body for 'noContent' case in this implementation
        if response.status_code == 200:
            logger.success(f"Deleted todo with ID: {todo_id}")
            return True
        elif response.status_code == 204:
            logger.success(f"Deleted todo with ID: {todo_id} (No Content)")
            return True
        else:
            logger.error(f"Failed: {response.status_code}")
            return False
    except Exception as e:
        logger.error(f"Error: {e}")
        return False

def test_error_handling():
    """Test error handling with non-existent ID"""
    logger.header("Testing Error Handling (GET non-existent todo)")
    try:
        response = requests.get(f"{API_URL}/99999", timeout=10)
        if response.status_code == 404:
            logger.success("Correctly returned 404 for non-existent todo")
            return True
        else:
            logger.error(f"Expected 404, got: {response.status_code}")
            return False
    except Exception as e:
        logger.error(f"Error: {e}")
        return False

def test_validation():
    """Test validation with invalid data"""
    logger.header("Testing Validation (POST with empty title)")
    
    invalid_todo = {
        "title": "",
        "description": "Invalid todo"
    }
    
    try:
        response = requests.post(
            API_URL,
            json=invalid_todo,
            headers={"Content-Type": "application/json"},
            timeout=10
        )
        if response.status_code == 400:
            logger.success("Correctly returned 400 for invalid data")
            return True
        else:
            logger.error(f"Expected 400, got: {response.status_code}")
            return False
    except Exception as e:
        logger.error(f"Error: {e}")
        return False

def run_all_tests():
    """Run all API tests"""
    global logger
    logger = TestLogger()
    
    start_time = datetime.now()
    
    logger.log(f"\n🚀 Todo API Test Suite", Colors.BOLD)
    logger.log(f"   Target: {BASE_URL}")
    logger.log(f"   Time: {start_time.strftime('%Y-%m-%d %H:%M:%S')}")
    logger.log(f"   Log File: {logger.log_file}\n")
    
    results = {"passed": 0, "failed": 0}
    
    # Infrastructure tests
    if test_health_check():
        results["passed"] += 1
    else:
        results["failed"] += 1
        logger.error("Service not ready. Please start docker-compose first.")
        log_file = logger.close()
        logger.log(f"\n📄 Results saved to: {log_file}")
        sys.exit(1)
    
    if test_swagger_ui():
        results["passed"] += 1
    else:
        results["failed"] += 1
    
    # CRUD tests
    if test_get_all_todos():
        results["passed"] += 1
    else:
        results["failed"] += 1
    
    # Create a todo for testing
    created_id = test_create_todo()
    if created_id:
        results["passed"] += 1
        
        if test_get_todo_by_id(created_id):
            results["passed"] += 1
        else:
            results["failed"] += 1
        
        if test_update_todo(created_id):
            results["passed"] += 1
        else:
            results["failed"] += 1
        
        if test_toggle_completed(created_id):
            results["passed"] += 1
        else:
            results["failed"] += 1
        
        if test_delete_todo(created_id):
            results["passed"] += 1
        else:
            results["failed"] += 1
    else:
        results["failed"] += 4
    
    # Filter and Search tests
    if test_filter_by_completed():
        results["passed"] += 1
    else:
        results["failed"] += 1
    
    if test_filter_by_priority():
        results["passed"] += 1
    else:
        results["failed"] += 1
    
    if test_search_todos():
        results["passed"] += 1
    else:
        results["failed"] += 1
    
    # Filter API tests (Specification pattern)
    if test_filter_api_basic():
        results["passed"] += 1
    else:
        results["failed"] += 1
    
    if test_filter_api_with_conditions():
        results["passed"] += 1
    else:
        results["failed"] += 1
    
    if test_filter_api_title_search():
        results["passed"] += 1
    else:
        results["failed"] += 1
    
    # Error handling tests
    if test_error_handling():
        results["passed"] += 1
    else:
        results["failed"] += 1
    
    if test_validation():
        results["passed"] += 1
    else:
        results["failed"] += 1
    
    # Summary
    end_time = datetime.now()
    duration = (end_time - start_time).total_seconds()
    
    logger.header("Test Summary")
    total = results["passed"] + results["failed"]
    logger.log(f"   Passed: {results['passed']}/{total}", Colors.GREEN)
    logger.log(f"   Failed: {results['failed']}/{total}", Colors.RED)
    logger.log(f"   Duration: {duration:.2f}s")
    
    if results["failed"] == 0:
        logger.log(f"\n🎉 All tests passed!", Colors.GREEN)
    else:
        logger.log(f"\n❌ Some tests failed.", Colors.RED)
    
    log_file = logger.close()
    print(f"\n📄 Results saved to: {log_file}")
    
    return 0 if results["failed"] == 0 else 1

if __name__ == "__main__":
    try:
        sys.exit(run_all_tests())
    except KeyboardInterrupt:
        print("\n\nTest interrupted.")
        if logger:
            logger.close()
        sys.exit(1)
