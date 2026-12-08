"""Python implementation placeholder: tests/load/reservation-load-test.py."""


import os
import random
import time

from locust import HttpUser, between, task


class ReservationLoadUser(HttpUser):
    wait_time = between(0.1, 0.5)

    host = os.getenv(
        "API_BASE_URL",
        "http://localhost:8080"
    )

    @task(5)
    def create_reservation(self):
        payload = {
            "userId": "00000000-0000-0000-0000-000000000001",
            "assetId": "00000000-0000-0000-0000-000000000002",
            "quantity": random.randint(1, 3),
            "start": "2030-01-01T10:00:00Z",
            "end": "2030-01-01T11:00:00Z"
        }

        self.client.post(
            "/api/v1/reservations",
            json=payload,
            headers={
                "Content-Type": "application/json",
                "X-Correlation-ID":
                    f"load-test-{time.time_ns()}"
            },
            name="POST /reservations"
        )

    @task(3)
    def list_reservations(self):
        self.client.get(
            "/api/v1/reservations",
            name="GET /reservations"
        )

    @task(2)
    def health_check(self):
        self.client.get(
            "/api/v1/admin/health",
            name="GET /health"
        )