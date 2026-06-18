#!/usr/bin/env bash
#
# Customer API demo — resolves UUID IDs from live seed data (fresh H2 database).
#
# Auth: customer / customer  (admin / admin used briefly to look up Mumbai cityID)
# Seed: Mumbai, PVR Andheri (Dune +2 days 18:00), INOX Malad (Oppenheimer +1 day 20:00)
# Discount: SAVE10 (10% off)
#
# Requires: curl, jq
#
# Usage: ./scripts/customer-api-curls.sh

set -euo pipefail

if ! command -v jq >/dev/null 2>&1; then
  echo "Error: jq is required. Install with: brew install jq" >&2
  exit 1
fi

BASE="${BASE:-http://localhost:8080}"
AUTH="customer:customer"
ADMIN_AUTH="admin:admin"

# Show dates follow DataInitializer: Oppenheimer = tomorrow, Dune = day after tomorrow.
if date -v+1d +%Y-%m-%d >/dev/null 2>&1; then
  OPPENHEIMER_DATE=$(date -v+1d +%Y-%m-%d)
  DUNE_DATE=$(date -v+2d +%Y-%m-%d)
else
  OPPENHEIMER_DATE=$(date -d "+1 day" +%Y-%m-%d)
  DUNE_DATE=$(date -d "+2 day" +%Y-%m-%d)
fi

echo "=== 0. Resolve seed IDs (admin lookup + customer browse) ==="
CITY_ID=$(curl -sS -u "$ADMIN_AUTH" "$BASE/api/admin/cities" \
  | jq -r '.[] | select(.name == "Mumbai") | .cityID')
if [[ -z "$CITY_ID" || "$CITY_ID" == "null" ]]; then
  echo "Error: Mumbai city not found. Is the app running with a fresh seed?" >&2
  exit 1
fi
echo "cityID=$CITY_ID"

OPPE_SHOW_ID=$(curl -sS -u "$AUTH" \
  "$BASE/api/shows?cityID=${CITY_ID}&date=${OPPENHEIMER_DATE}" \
  | jq -r '.[] | select(.movieTitle == "Oppenheimer") | .showID')
DUNE_SHOW_ID=$(curl -sS -u "$AUTH" \
  "$BASE/api/shows?cityID=${CITY_ID}&date=${DUNE_DATE}" \
  | jq -r '.[] | select(.movieTitle == "Dune: Part Three") | .showID')

if [[ -z "$OPPE_SHOW_ID" || "$OPPE_SHOW_ID" == "null" ]]; then
  echo "Error: Oppenheimer show not found for date $OPPENHEIMER_DATE" >&2
  exit 1
fi
if [[ -z "$DUNE_SHOW_ID" || "$DUNE_SHOW_ID" == "null" ]]; then
  echo "Error: Dune show not found for date $DUNE_DATE" >&2
  exit 1
fi
echo "oppenheimer showID=$OPPE_SHOW_ID (date=$OPPENHEIMER_DATE)"
echo "dune showID=$DUNE_SHOW_ID (date=$DUNE_DATE)"
echo

echo "=== 1. Browse Oppenheimer in Mumbai ($OPPENHEIMER_DATE) ==="
curl -sS -u "$AUTH" \
  "$BASE/api/shows?cityID=${CITY_ID}&date=${OPPENHEIMER_DATE}" | jq .
echo

echo "=== 2. Browse Dune: Part Three in Mumbai ($DUNE_DATE) ==="
curl -sS -u "$AUTH" \
  "$BASE/api/shows?cityID=${CITY_ID}&date=${DUNE_DATE}" | jq .
echo

echo "=== 3. Seat map for Dune show (row A seats 1–2) ==="
SEAT_MAP=$(curl -sS -u "$AUTH" "$BASE/api/shows/${DUNE_SHOW_ID}/seats")
echo "$SEAT_MAP" | jq .
SHOW_SEAT_A1=$(echo "$SEAT_MAP" | jq -r '.[] | select(.rowLabel == "A" and .seatNumber == 1) | .showSeatID')
SHOW_SEAT_A2=$(echo "$SEAT_MAP" | jq -r '.[] | select(.rowLabel == "A" and .seatNumber == 2) | .showSeatID')
SHOW_SEAT_B1=$(echo "$SEAT_MAP" | jq -r '.[] | select(.rowLabel == "B" and .seatNumber == 1) | .showSeatID')
SHOW_SEAT_B2=$(echo "$SEAT_MAP" | jq -r '.[] | select(.rowLabel == "B" and .seatNumber == 2) | .showSeatID')
if [[ -z "$SHOW_SEAT_A1" || "$SHOW_SEAT_A1" == "null" || -z "$SHOW_SEAT_A2" || "$SHOW_SEAT_A2" == "null" ]]; then
  echo "Error: Could not resolve showSeatIDs for row A seats 1 and 2" >&2
  exit 1
fi
echo "showSeatIDs: $SHOW_SEAT_A1, $SHOW_SEAT_A2"
echo

echo "=== 4.1. Hold row A seats 1 & 2 on Dune show ==="
HOLD_RESPONSE=$(curl -sS -u "$AUTH" -H "Content-Type: application/json" \
  -X POST "$BASE/api/bookings/hold" \
  -d "{\"showID\":\"${DUNE_SHOW_ID}\",\"showSeatIDs\":[\"${SHOW_SEAT_A1}\",\"${SHOW_SEAT_A2}\"]}")
echo "$HOLD_RESPONSE" | jq .
BOOKING_ID=$(echo "$HOLD_RESPONSE" | jq -r '.bookingID')
if [[ -z "$BOOKING_ID" || "$BOOKING_ID" == "null" ]]; then
  echo "Error: hold did not return bookingID" >&2
  exit 1
fi
echo "bookingID=$BOOKING_ID"
echo

echo "=== 4.2. Hold same seats again (expect seat_unavailable / HTTP 409) ==="
curl -sS -w "\nHTTP %{http_code}\n" -u "$AUTH" -H "Content-Type: application/json" \
  -X POST "$BASE/api/bookings/hold" \
  -d "{\"showID\":\"${DUNE_SHOW_ID}\",\"showSeatIDs\":[\"${SHOW_SEAT_A1}\",\"${SHOW_SEAT_A2}\"]}"
echo


echo "=== 5.1. Pay booking with SAVE10 discount ==="
curl -sS -u "$AUTH" -H "Content-Type: application/json" \
  -X POST "$BASE/api/bookings/${BOOKING_ID}/pay" \
  -d '{"discountCode":"SAVE10","paymentMethod":"CARD"}' | jq .
echo


echo "=== 5. Confirm booking"
curl -sS -u "$AUTH" -H "Content-Type: application/json" \
  -X POST "$BASE/api/bookings/${BOOKING_ID}/confirm" | jq .
echo

echo "=== 6. My booking history ==="
curl -sS -u "$AUTH" "$BASE/api/bookings" | jq .
echo

echo "=== 7. Booking detail ==="
curl -sS -u "$AUTH" "$BASE/api/bookings/${BOOKING_ID}" | jq .
echo

echo "=== 8. Cancel booking (100% refund — show is 48h+ away) ==="
curl -sS -u "$AUTH" -X POST "$BASE/api/bookings/${BOOKING_ID}/cancel" | jq .
echo

echo "=== 9. Verify booking is CANCELLED ==="
curl -sS -u "$AUTH" "$BASE/api/bookings/${BOOKING_ID}" | jq .
echo

echo "=== 10. Customer blocked from admin API (expect HTTP 403) ==="
curl -sS -o /dev/null -w "HTTP %{http_code}\n" -u "$AUTH" \
  "$BASE/api/admin/cities"
echo


echo "=== 11.1. Hold different seats to demonstrate confirming heldBooking using different bookingId, then caller bookingId is marked for refund"
HOLD_RESPONSE_B=$(curl -sS -u "$AUTH" -H "Content-Type: application/json" \
  -X POST "$BASE/api/bookings/hold" \
  -d "{\"showID\":\"${DUNE_SHOW_ID}\",\"showSeatIDs\":[\"${SHOW_SEAT_B1}\",\"${SHOW_SEAT_B2}\"]}")
echo "$HOLD_RESPONSE_B" | jq .
BOOKING_ID_B=$(echo "$HOLD_RESPONSE_B" | jq -r '.bookingID')
if [[ -z "$BOOKING_ID_B" || "$BOOKING_ID_B" == "null" ]]; then
  echo "Error: hold did not return bookingID" >&2
  exit 1
fi
echo "bookingID=$BOOKING_ID_B"

echo
echo "========== sleep for 5 seconds for seats to be released ============"
echo
sleep 5



echo "=== 11.2. Pay booking with SAVE10 discount ==="
curl -sS -u "$AUTH" -H "Content-Type: application/json" \
  -X POST "$BASE/api/bookings/${BOOKING_ID_B}/pay" \
  -d '{"discountCode":"SAVE10","paymentMethod":"CARD"}' | jq .
echo


echo "=== 11.3. Attempt confirmation of bookingID_B which should be failed and marked for refund"
curl -sS -u "$AUTH" -H "Content-Type: application/json" \
  -X POST "$BASE/api/bookings/${BOOKING_ID_B}/confirm" \
  -d '{"discountCode":"SAVE10","paymentMethod":"CARD"}' | jq .
echo


echo "Done."
