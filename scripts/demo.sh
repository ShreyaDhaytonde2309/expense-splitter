set -euo pipefail

api=${API_URL:-http://localhost:8080}/api/v1
password="demo-$(openssl rand -hex 12)"
run=$(date +%s)

send() {
  curl -sS --fail-with-body -H 'Content-Type: application/json' "$@"
}

register() {
  send -d "{\"email\":\"$1-$run@example.test\",\"displayName\":\"$1\",\"password\":\"$password\"}" "$api/auth/register" | jq -r .id
}

token() {
  send -d "{\"email\":\"$1-$run@example.test\",\"password\":\"$password\"}" "$api/auth/login" | jq -r .accessToken
}

asha=$(register asha)
ravi=$(register ravi)
meera=$(register meera)
auth="Authorization: Bearer $(token asha)"

group=$(send -H "$auth" -d '{"name":"Goa trip","currency":"INR"}' "$api/groups" | jq -r .id)
for name in ravi meera; do
  send -H "$auth" -d "{\"email\":\"$name-$run@example.test\"}" "$api/groups/$group/members" > /dev/null
done

everyone="[{\"userId\":\"$asha\"},{\"userId\":\"$ravi\"},{\"userId\":\"$meera\"}]"
add_expense() {
  send -H "$auth" -H "Idempotency-Key: demo-$run-$1" \
    -d "{\"paidBy\":\"$2\",\"description\":\"$1\",\"amountMinor\":$3,\"splitType\":\"EQUAL\",\"participants\":$everyone}" \
    "$api/groups/$group/expenses" > /dev/null
}

add_expense hotel "$asha" 900000
add_expense dinner "$ravi" 300000

echo "Balances"
send -H "$auth" "$api/groups/$group/balances" | jq .
echo "Settlement plan"
send -H "$auth" "$api/groups/$group/settlement-plan" | jq .
