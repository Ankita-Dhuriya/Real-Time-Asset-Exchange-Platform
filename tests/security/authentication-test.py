"""Python implementation placeholder: tests/security/authentication-test.py."""
import os

import requests


BASE_URL = os.getenv(
    "API_BASE_URL",
    "http://localhost:8080"
)


def test_missing_token_is_rejected():
    response = requests.get(
        f"{BASE_URL}/api/v1/reservations",
        timeout=10
    )

    assert response.status_code in (
        401,
        403
    ), (
        "Protected endpoint accepted "
        "request without authentication"
    )


def test_invalid_token_is_rejected():
    response = requests.get(
        f"{BASE_URL}/api/v1/reservations",
        headers={
            "Authorization": "Bearer invalid-token"
        },
        timeout=10
    )

    assert response.status_code in (
        401,
        403
    )


def test_malformed_authorization_header():
    response = requests.get(
        f"{BASE_URL}/api/v1/reservations",
        headers={
            "Authorization": "NotBearer token"
        },
        timeout=10
    )

    assert response.status_code in (
        401,
        403
    )


if __name__ == "__main__":
    test_missing_token_is_rejected()
    test_invalid_token_is_rejected()
    test_malformed_authorization_header()

    print(
        "Authentication security tests passed."
    )