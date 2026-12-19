import asyncio

import pytest

from app.services.ai.nl_parser import (
    extract_money,
    match_category,
    parse_quick_add,
    parse_text,
    remove_money,
    split_sentences,
)


def test_split_by_comma():
    assert split_sentences("phở 50k, grab 35k") == ["phở 50k", "grab 35k"]


def test_split_by_va_conjunction():
    assert split_sentences("ăn phở 50k và uống cà phê 30k") == ["ăn phở 50k", "uống cà phê 30k"]


def test_split_by_roi_conjunction():
    assert split_sentences("đổ xăng 100k rồi mua nước 10k") == ["đổ xăng 100k", "mua nước 10k"]


def test_split_mixed_separators_into_many_parts():
    assert split_sentences("phở 50k, grab 35k và cà phê 20k rồi bánh 10k") == [
        "phở 50k",
        "grab 35k",
        "cà phê 20k",
        "bánh 10k",
    ]


def test_split_keeps_word_that_merely_starts_with_va():
    # "vàng" bắt đầu bằng "và" nhưng là 1 từ khác, không được tách
    assert split_sentences("mua vàng 500k") == ["mua vàng 500k"]


def test_split_conjunction_is_case_insensitive():
    assert split_sentences("Phở 50k VÀ grab 35k") == ["Phở 50k", "grab 35k"]


def test_split_without_separator_returns_single_part():
    assert split_sentences("phở 50k") == ["phở 50k"]


def test_split_drops_empty_parts():
    assert split_sentences("phở 50k,, grab 35k,") == ["phở 50k", "grab 35k"]


def test_split_empty_or_blank_text_returns_empty_list():
    assert split_sentences("") == []
    assert split_sentences("   ") == []


@pytest.mark.parametrize(
    "text, expected",
    [
        ("50k", 50000),
        ("50K", 50000),
        ("50 nghìn", 50000),
        ("50 ngàn", 50000),
        ("500.000đ", 500000),
        ("1.500.000đ", 1500000),
        ("500.000 VND", 500000),
        ("50000đ", 50000),
        ("50000", 50000),
        ("35", 35),
        ("500.000", 500000),
    ],
)
def test_extract_money_common_formats(text, expected):
    assert extract_money(text) == expected


def test_extract_money_finds_amount_inside_sentence():
    assert extract_money("phở 50k") == 50000


def test_extract_money_returns_none_when_no_amount():
    assert extract_money("ăn phở") is None
    assert extract_money("") is None


def test_extract_money_unit_must_stand_alone():
    # "kem" không phải đơn vị "k"; "2" là số trần dính chữ nên không rõ nghĩa -> không nhận làm số tiền
    assert extract_money("mua 2 kem") is None


def test_extract_money_takes_first_amount_from_left():
    assert extract_money("phở 50k giảm 10k") == 50000


@pytest.mark.parametrize("money, expected", [
    ("12 triệu 300 nghìn", 12_300_000),
    ("2 triệu 500 nghìn đồng", 2_500_000),
    ("2 trieu 50 ngan", 2_050_000),
    ("2tr 5k", 2_005_000),
    ("1tr5", 1_500_000),
    ("1TR05", 1_050_000),
    ("1tr005", 1_005_000),
    ("50.000 đồng", 50_000),
    ("50,000 dong", 50_000),
    ("999999 triệu 999 nghìn", 999_999_999_000),
])
def test_vietnamese_money_is_consumed_as_one_span(money, expected):
    text = f"tiền trọ {money} hôm qua"
    assert extract_money(text) == expected
    assert remove_money(text) == "tiền trọ hôm qua"


@pytest.mark.parametrize("text", [
    "1tr5000", "2 triệu 1000 nghìn", "1,5 triệu 200 nghìn", "-1tr5", "1000000tr5",
    "tiền nhà tháng 12", "tiền nhà thang 12/2026", "ăn sáng ngày 20", "học phí năm 2026",
])
def test_invalid_compounds_and_calendar_numbers_are_not_money(text):
    assert extract_money(text) is None


@pytest.mark.parametrize("date", ["ngày 12/05", "ngày 1 / 5 / 2026", "ngày 20-12-2026", "tháng 12/2026"])
def test_calendar_prefix_keeps_full_date_out_of_amount(date):
    assert extract_money(f"cà phê {date}") is None
    assert extract_money(f"cà phê {date} 35000") == 35_000


def test_month_marker_does_not_hide_a_real_payment():
    assert extract_money("tiền nhà tháng 12 2500000") == 2_500_000
    assert extract_money("lương mỗi tháng 12 triệu") == 12_000_000
    assert extract_money("mỗi tháng 1tr5") == 1_500_000
    assert extract_money("tháng 12.500.000đ") == 12_500_000


def test_split_then_extract_money_for_each_part():
    parts = split_sentences("phở 50k, grab 35k")

    assert [extract_money(part) for part in parts] == [50000, 35000]


def test_remove_money_keeps_the_rest_of_the_part():
    assert remove_money("phở 50k") == "phở"
    assert remove_money("2 banh mi 40k") == "2 banh mi"
    assert remove_money("mua 2 kem") == "mua 2 kem"
    assert remove_money("ăn phở") == "ăn phở"


@pytest.mark.parametrize(
    "text, expected",
    [
        ("2 banh mi 40k", 40000),
        ("ăn 2 tô phở 90k", 90000),
        ("2 ly 90k", 90000),
        ("ăn sáng 16/12 35k", 35000),
        ("chuyển khoản 16/12/2026 500.000đ", 500000),
    ],
)
def test_extract_money_prefers_amount_with_unit_over_quantity_and_date(text, expected):
    assert extract_money(text) == expected


@pytest.mark.parametrize("text", ["ăn sáng 16/12", "ăn 2 tô 3 ly", "mua 3 củ"])
def test_extract_money_ambiguous_bare_numbers_return_none(text):
    assert extract_money(text) is None


def test_extract_money_single_bare_number_standing_alone_is_vnd():
    assert extract_money("phở 35000") == 35000


@pytest.mark.parametrize("text", ["1.500k", "12.5", "1.2.3"])
def test_extract_money_unsupported_number_format_returns_none(text):
    assert extract_money(text) is None


@pytest.mark.parametrize(
    "text, expected",
    [
        ("3 triệu", 3000000),
        ("3 trieu", 3000000),
        ("12 TR", 12000000),
        ("1.5tr", 1500000),
        ("12.5k", 12500),
    ],
)
def test_extract_money_million_unit_and_decimal_formats(text, expected):
    assert extract_money(text) == expected


@pytest.mark.parametrize("text, expected", [
    ("nhận lương 10tr", 10000000), ("1.5tr", 1500000), ("1,5 triệu", 1500000),
    ("50 nghìn", 50000), ("70 ngàn", 70000), ("cafe 45k", 45000),
    ("16/12 ăn trưa 45k", 45000), ("5/1 ăn trưa 45000", 45000),
    ("1đ", 1), ("999.999.999.999đ", 999999999999), ("1000000000000", None),
    ("-50k", None), ("chi - 50.000đ", None), ("−50k", None), ("0đ", None),
    ("1500000000000k", None), ("9" * 5000 + "k", None),
])
def test_quick_add_amount_boundaries(text, expected):
    assert extract_money(text) == expected


def test_unrecognized_words_reduce_confidence():
    category, confidence = match_category("xyz phở abc")
    assert category == "Ăn uống"
    assert 0 < confidence < 0.4


@pytest.mark.parametrize(
    "text, expected",
    [
        ("1,5 triệu", 1500000),
        ("2,25tr", 2250000),
        ("12,5k", 12500),
        ("35,000đ", 35000),
        ("1,500,000đ", 1500000),
    ],
)
def test_extract_money_comma_as_decimal_or_thousand_separator(text, expected):
    assert extract_money(text) == expected


def test_split_keeps_comma_between_digits_inside_number():
    assert split_sentences("cà phê 35,000đ") == ["cà phê 35,000đ"]
    assert split_sentences("cà phê 12,5k") == ["cà phê 12,5k"]


def test_split_comma_next_to_non_digit_still_separates():
    assert split_sentences("phở 50k,grab 35k") == ["phở 50k", "grab 35k"]
    assert split_sentences("phở 50, grab 35k") == ["phở 50", "grab 35k"]


@pytest.mark.parametrize("text, parts", [
    ("ăn trưa 35k nước 15k", ["ăn trưa 35k", "nước 15k"]),
    ("ăn 45k; xăng 50k", ["ăn 45k", "xăng 50k"]),
    ("ăn 45k\nxăng 50k", ["ăn 45k", "xăng 50k"]),
    ("ăn 45k 2 ly cà phê 50k grab 20k", ["ăn 45k", "2 ly cà phê 50k", "grab 20k"]),
    ("lương 12 triệu 300 nghìn trọ 1tr5", ["lương 12 triệu 300 nghìn", "trọ 1tr5"]),
])
def test_split_adjacent_payment_descriptions(text, parts):
    assert split_sentences(text) == parts


@pytest.mark.parametrize("text", [
    "phở 50k giảm 10k", "cà phê 35k còn 30k", "mua sách 50k tổng cộng 50k",
    "phở 50k thối lại 5k", "giá từ 50k đến 100k", "2 ly trà 35k", "trọ 2 triệu 500 nghìn",
])
def test_dont_split_one_payment_or_discount(text):
    assert split_sentences(text) == [text]


def test_ambiguous_category_does_not_drop_a_payment():
    items = parse_text("ăn trưa 35k nước 15k")
    assert [item.amount for item in items] == [35_000, 15_000]


def test_split_by_plus_sign():
    assert split_sentences("ăn 50k + cà phê 25k") == ["ăn 50k", "cà phê 25k"]


def test_match_category_unambiguous_keyword_has_full_confidence():
    category, confidence = match_category("phở")

    assert category == "Ăn uống"
    assert confidence == pytest.approx(1.0)


def test_match_category_ambiguous_keyword_lowers_confidence():
    # Trong seed, "grab" có ở 3 note Di chuyển và 1 note Lương -> confidence 3/4
    category, confidence = match_category("grab")

    assert category == "Di chuyển"
    assert confidence == pytest.approx(0.75)


def test_match_category_picks_category_with_highest_total_score():
    # uống: 1 điểm Ăn uống; cà, phê: mỗi từ 3/4 điểm Ăn uống -> (1 + 0.75 + 0.75) / 3 từ khớp
    category, confidence = match_category("uống cà phê")

    assert category == "Ăn uống"
    assert confidence == pytest.approx(2.5 / 3)


def test_match_category_unknown_words_returns_none():
    assert match_category("xyz abc") == (None, 0.0)
    assert match_category("") == (None, 0.0)


def test_parse_text_example_sentence_gives_two_items():
    parts = parse_text("phở 50k, grab 35k")

    assert len(parts) == 2
    assert (parts[0].amount, parts[0].category_name) == (50000, "Ăn uống")
    assert parts[0].confidence == pytest.approx(1.0)
    assert (parts[1].amount, parts[1].category_name) == (35000, "Di chuyển")
    assert parts[1].confidence == pytest.approx(0.75)


def test_parse_text_splits_three_transactions_in_one_sentence():
    parts = parse_text("ăn phở 50k và uống cà phê 30k rồi đổ xăng 100k")

    assert [(part.amount, part.category_name) for part in parts] == [
        (50000, "Ăn uống"),
        (30000, "Ăn uống"),
        (100000, "Di chuyển"),
    ]


def test_parse_text_part_without_money_needs_manual_entry():
    parts = parse_text("xin chào, phở 50k")

    assert parts[0] == (None, None, 0.0)
    assert (parts[1].amount, parts[1].category_name) == (50000, "Ăn uống")


def test_parse_text_unknown_words_keep_amount_but_no_category():
    assert parse_text("abc 50k") == [(50000, None, 0.0)]


def test_parse_text_quantity_and_date_do_not_become_the_amount():
    parts = parse_text("2 banh mi 40k, ăn sáng 16/12 35k")

    assert [part.amount for part in parts] == [40000, 35000]


def test_parse_text_ambiguous_part_needs_manual_entry():
    assert parse_text("ăn sáng 16/12") == [(None, None, 0.0)]


def test_parse_text_comma_inside_number_gives_single_item():
    parts = parse_text("cà phê 35,000đ")

    assert [(part.amount, part.category_name) for part in parts] == [(35000, "Ăn uống")]


def test_parse_text_plus_sign_gives_two_items():
    parts = parse_text("ăn 50k + cà phê 25k")

    assert [(part.amount, part.category_name) for part in parts] == [
        (50000, "Ăn uống"),
        (25000, "Ăn uống"),
    ]


def test_parse_text_empty_text_returns_empty_list():
    assert parse_text("") == []
    assert parse_text("   ") == []


class FakeCategoryPool:
    def __init__(self, rows):
        self._rows = rows
        self.fetch_args = None

    async def fetch(self, query, *args):
        assert "FROM categories" in query
        self.fetch_args = args
        return self._rows


def test_parse_quick_add_maps_category_name_to_whitelist_id():
    pool = FakeCategoryPool(
        [
            {"id": "sys_an_uong", "name": "Ăn uống"},
            {"id": "sys_di_chuyen", "name": "Di chuyển"},
        ]
    )

    items = asyncio.run(parse_quick_add(pool, "user-1", "phở 50k, grab 35k"))

    assert pool.fetch_args == ("user-1",)
    assert [(amount, category_id) for amount, category_id, _ in items] == [
        (50000, "sys_an_uong"),
        (35000, "sys_di_chuyen"),
    ]
    assert items[0][2] == pytest.approx(1.0)
    assert items[1][2] == pytest.approx(0.75)


def test_parse_quick_add_category_missing_from_whitelist_gives_none():
    # "Di chuyển" không còn trong whitelist của user (đã xoá) -> category_id None, amount vẫn giữ
    pool = FakeCategoryPool([{"id": "sys_an_uong", "name": "Ăn uống"}])

    items = asyncio.run(parse_quick_add(pool, "user-1", "phở 50k, grab 35k"))

    assert [(amount, category_id) for amount, category_id, _ in items] == [
        (50000, "sys_an_uong"),
        (35000, None),
    ]


def test_parse_quick_add_system_category_wins_over_same_name_user_category():
    # Query xếp category hệ thống (user_id NULL) lên trước; trùng tên thì lấy dòng đầu
    pool = FakeCategoryPool(
        [
            {"id": "sys_an_uong", "name": "Ăn uống"},
            {"id": "user-cat-1", "name": "Ăn uống"},
        ]
    )

    items = asyncio.run(parse_quick_add(pool, "user-1", "phở 50k"))

    assert items[0][1] == "sys_an_uong"
