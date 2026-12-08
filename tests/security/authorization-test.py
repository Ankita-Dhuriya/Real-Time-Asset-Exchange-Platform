"""Python implementation placeholder: tests/security/authorization-test.py."""
import os

import requests


BASE_URL = os.getenv(
    "API_BASE_URL",
    "http://localhost:8080"
)

USER_TOKEN = os.getenv(
    "TEST_USER_TOKEN",
    "USER_TOKEN_REQUIRED"
)


def test_user_cannot_access_admin():
    response = requests.get(
        f"{BASE_URL}/api/v1/admin/health",
        headers={
            "Authorization":
                f"Bearer {USER_TOKEN}"
        },
        timeout=10
    )

    assert response.status_code in (
        401,
        403,
        404
    )


def test_user_cannot_modify_other_provider_assets():
    response = requests.patch(
        f"{BASE_URL}/api/v1/assets/"
        "00000000-0000-0000-0000-000000000001/status",
        json={
            "status": "MAINTENANCE"
        },
        headers={
            "Authorization":
                f"Bearer {USER_TOKEN}"
        },
        timeout=10
    )

    assert response.status_code in (
        401,
        403,
        404
    )


if __name__ == "__main__":
    test_user_cannot_access_admin()
    test_user_cannot_modify_other_provider_assets()

    print(
        "Authorization tests passed."
    )