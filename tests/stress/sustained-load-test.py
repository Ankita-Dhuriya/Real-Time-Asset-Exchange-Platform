"""Python implementation placeholder: tests/stress/sustained-load-test.py."""
import os
import statistics
import time
from concurrent.futures import ThreadPoolExecutor

import requests


BASE_URL = os.getenv(
    "API_BASE_URL",
    "http://localhost:8080"
)

DURATION_SECONDS = int(
    os.getenv("DURATION_SECONDS", "300")
)

WORKERS = int(
    os.getenv("WORKERS", "50")
)

TARGET = (
    f"{BASE_URL}/api/v1/marketplace/search"
)


def make_request():
    start = time.perf_counter()

    try:
        response = requests.get(
            TARGET,
            params={"query": "drone"},
            timeout=10
        )

        latency = (
            time.perf_counter() - start
        ) * 1000

        return response.status_code, latency

    except requests.RequestException:
        latency = (
            time.perf_counter() - start
        ) * 1000

        return 599, latency


def main():
    results = []

    deadline = (
        time.time() + DURATION_SECONDS
    )

    with ThreadPoolExecutor(
        max_workers=WORKERS
    ) as executor:

        while time.time() < deadline:
            futures = [
                executor.submit(make_request)
                for _ in range(WORKERS)
            ]

            for future in futures:
                results.append(
                    future.result()
                )

    latencies = [
        latency
        for status, latency in results
        if status < 500
    ]

    failures = [
        result
        for result in results
        if result[0] >= 500
    ]

    print(
        f"Total requests: {len(results)}"
    )

    print(
        f"Server failures: {len(failures)}"
    )

    if latencies:
        print(
            f"Average latency: "
            f"{statistics.mean(latencies):.2f} ms"
        )

        print(
            f"Max latency: "
            f"{max(latencies):.2f} ms"
        )

    error_rate = (
        len(failures) / len(results)
        if results
        else 0
    )

    print(
        f"Failure rate: "
        f"{error_rate * 100:.2f}%"
    )


if __name__ == "__main__":
    main()