#!/bin/sh
# QR-05: shows login and permissions with the running demo. Stops at the first unexpected answer.
set -eu

API=https://localhost:8443
LOGIN=http://localhost:9100/demo/token

token() {
  curl --silent --show-error --fail "$LOGIN" -d grant_type=client_credentials -d client_id="$1" -d client_secret=not-checked |
    sed -n 's/.*"access_token" *: *"\([^"]*\)".*/\1/p'
}

# request <expected status> <description> <token> <curl arguments>
request() {
  expected=$1
  description=$2
  token=$3
  shift 3
  # --insecure: the certificate of the demo is self-signed
  answer=$(curl --silent --show-error --insecure --write-out ' %{http_code}' \
    -H "Authorization: Bearer $token" -H "Content-Type: application/json" "$@")
  status=${answer##* }
  echo "$status  $description"
  if [ "$status" != "$expected" ]; then
    echo "Expected $expected, but got: $answer" >&2
    exit 1
  fi
}

patient=$(token demo-patient-01)
other_patient=$(token demo-patient-02)
doctor=$(token demo-staff-01)
assistant=$(token demo-staff-02)
doctor_elsewhere=$(token demo-staff-03)
new_name='{"id": 1, "name": "Demo-Praxis 1 (neu)", "phone": "000000", "fax": "000000", "email": "praxis01@example.org"}'

echo "Chat 1 belongs to patient 1 and office 1"
request 200 "the patient writes a message" "$patient" "$API/chat/message/1" -d "Guten Tag"
request 200 "an assistant of the office reads it" "$assistant" "$API/chat/message/1"
request 404 "another patient does not even learn that the chat exists" "$other_patient" "$API/chat/message/1"
request 404 "neither does a doctor of another office" "$doctor_elsewhere" "$API/chat/message/1"
request 401 "a changed token is refused" "${patient}x" "$API/chat/message/1"

echo "Office 1 gets a new name"
request 403 "an assistant may not do that" "$assistant" -X PUT "$API/office" -d "$new_name"
request 404 "a doctor of another office may not either" "$doctor_elsewhere" -X PUT "$API/office" -d "$new_name"
request 200 "a doctor of office 1 may" "$doctor" -X PUT "$API/office" -d "$new_name"
