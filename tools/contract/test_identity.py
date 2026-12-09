"""A throw-away identity for contract runs (step 12, ADR0012): never used by a deployed service.

Creates an RSA key, writes its JWKS to <out>/jwks.json (serve that directory, point
LARDER_JWKS_URI at it) and prints a bearer token for Lena with both scopes and the roles
cook and community, valid for three hours. --premium gives Lena the premium claim (INV-28);
--chef-token <file> also writes a token for chef Marco (role chef) to <file>, signed by the same key.

Usage: python3 test_identity.py <out-dir> [--premium] [--chef-token <file>]
"""

import argparse
import json
import time
from pathlib import Path

import jwt
from cryptography.hazmat.primitives.asymmetric import rsa
from jwt.algorithms import RSAAlgorithm

LENA = "f64e07f0-f9e7-4b7a-8695-e7a8b3ef5074"
MARCO = "39a7aed5-2e50-48c8-8aa6-f3afa9f03f74"
KEY_ID = "contract-run"


def main(out_dir: str, premium: bool, chef_token: str | None) -> None:
    key = rsa.generate_private_key(public_exponent=65537, key_size=2048)
    public_jwk = json.loads(RSAAlgorithm.to_jwk(key.public_key()))
    public_jwk.update({"kid": KEY_ID, "use": "sig", "alg": "RS256"})
    out = Path(out_dir)
    out.mkdir(parents=True, exist_ok=True)
    (out / "jwks.json").write_text(json.dumps({"keys": [public_jwk]}))
    now = int(time.time())

    def token(sub: str, roles: list[str], is_premium: bool) -> str:
        claims = {
            "iss": "https://larder.org",
            "aud": "cooking-assistance",
            "sub": sub,
            "roles": roles,
            "premium": is_premium,
            "scope": "help:read help:write",
            "iat": now,
            "exp": now + 3 * 3600,
        }
        return jwt.encode(claims, key, algorithm="RS256", headers={"kid": KEY_ID})

    print(token(LENA, ["cook", "community"], premium))
    if chef_token:
        Path(chef_token).write_text(token(MARCO, ["chef"], False))


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("out_dir")
    parser.add_argument("--premium", action="store_true")
    parser.add_argument("--chef-token")
    args = parser.parse_args()
    main(args.out_dir, args.premium, args.chef_token)
