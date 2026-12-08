"""Python implementation placeholder: tests/load/marketplace-load-test.py."""

import os
import random

from locust import HttpUser, between, task


class MarketplaceLoadUser(HttpUser):
    wait_time = between(0.05, 0.3)

    host = os.getenv(
        "API_BASE_URL",
        "http://localhost:8080"
    )

    queries = [
        "drone",
        "satellite",
        "edge",
        "gpu",
        "device",
        "fleet"
    ]

    @task(8)
    def search_assets(self):
        query = random.choice(self.queries)

        self.client.get(
            "/api/v1/marketplace/search",
            params={
                "query": query
            },
            name="GET /marketplace/search"
        )

    @task(4)
    def availability_search(self):
        self.client.get(
            "/api/v1/marketplace/search/availability",
            params={
                "query": random.choice(self.queries),
                "start": "2030-01-01T10:00:00Z",
                "end": "2030-01-01T11:00:00Z"
            },
            name="GET /marketplace/search/availability"
        )

    @task(1)
    def health(self):
        self.client.get(
            "/api/v1/admin/health",
            name="GET /health"
        )