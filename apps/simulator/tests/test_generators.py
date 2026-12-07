"""Python implementation placeholder: apps/simulator/tests/test_generators.py."""
from generators.asset_generator import AssetGenerator
from generators.event_generator import EventGenerator
from generators.request_generator import RequestGenerator
from generators.user_generator import UserGenerator


def test_user_generator_count() -> None:
    users = UserGenerator(seed=1).generate(10)

    assert len(users) == 10
    assert len({user.user_id for user in users}) == 10


def test_asset_generator_count() -> None:
    assets = AssetGenerator(seed=1).generate(10)

    assert len(assets) == 10

    for asset in assets:
        assert -90 <= asset.latitude <= 90
        assert -180 <= asset.longitude <= 180


def test_request_generator() -> None:
    users = UserGenerator(seed=1).generate(2)
    assets = AssetGenerator(seed=1).generate(2)

    generator = RequestGenerator(seed=1)

    request = generator.generate(
        users=users,
        assets=assets,
    )

    assert request.request_id
    assert request.user_id in {
        user.user_id for user in users
    }
    assert request.asset_id in {
        asset.asset_id for asset in assets
    }


def test_event_generator() -> None:
    assets = AssetGenerator(seed=1).generate(1)

    generator = EventGenerator(seed=1)

    event = generator.generate(
        asset=assets[0],
        sequence=7,
    )

    assert event.event_id
    assert event.asset_id == assets[0].asset_id
    assert event.sequence == 7


def test_event_batch() -> None:
    assets = AssetGenerator(seed=1).generate(2)

    events = EventGenerator(seed=1).generate_batch(
        assets=assets,
        count=20,
    )

    assert len(events) == 20