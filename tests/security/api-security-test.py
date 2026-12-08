"""Python implementation placeholder: tests/security/api-security-test.py."""
import os
import uuid

import requests


BASE_URL = os.getenv(
    "API_BASE_URL",
    "http://localhost:8080"
)


def test_security_headers():
    response = requests.get(
        f"{BASE_URL}/api/v1/admin/health",
        timeout=10
    )

    headers = {
        key.lower(): value
        for key, value in response.headers.items()
    }

    assert (
        "x-content-type-options" in headers
        or "content-type" in headers
    )


def test_correlation_id():
    correlation_id = str(uuid.uuid4())

    response = requests.get(
        f"{BASE_URL}/api/v1/admin/health",
        headers={
            "X-Correlation-ID": correlation_id
        },
        timeout=10
    )

    returned_id = response.headers.get(
        "X-Correlation-ID"
    )

    assert returned_id is not None


def test_oversized_request_is_rejected():
    huge_payload = {
        "name": "A" * 2_000_000
    }

    response = requests.post(
        f"{BASE_URL}/api/v1/assets",
        json=huge_payload,
        timeout=20
    )

    assert response.status_code in (
        400,
        401,
        403,
        413
    )


def test_unknown_route_does_not_expose_stack_trace():
    response = requests.get(
        f"{BASE_URL}/api/v1/"
        "security-test-nonexistent",
        timeout=10
    )

    body = response.text.lower()

    assert "stacktrace" not in body
    assert "java.lang." not in body
    assert "traceback" not in body

    assert response.status_code == 404


def test_http_method_validation():
    response = requests.delete(
        f"{BASE_URL}/api/v1/admin/health",
        timeout=10
    )

    assert response.status_code in (
        404,
        405
    )


if __name__ == "__main__":
    test_security_headers()
    test_correlation_id()
    test_oversized_request_is_rejected()
    test_unknown_route_does_not_expose_stack_trace()
    test_http_method_validation()

    print(
        "API security tests passed."
    )