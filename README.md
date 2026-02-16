Aadhaar JWT to QR Code Generator (RS256 Signed)

This script:

Generates a signed JWT using RS256

Converts the JWT into a compressed numeric format

Encodes it into a Base10 string

Generates a QR code containing a redirect URL with the encoded value

This is typically used for Aadhaar App intent based flows or offline credential sharing via QR.

🔐 Step 1: Load RSA Private Key
with open('rsaprivkey.pem', 'r') as key_file:
    SECRET_KEY = key_file.read()


The script loads an RSA private key from:

rsaprivkey.pem


This key is used to sign the JWT using:

RS256 algorithm

⏱ Step 2: Generate Timestamps
iat = current time
exp = iat + 300 seconds


• iat → Issued at time
• exp → Expiry time (5 minutes validity)

This ensures the token is short lived and secure.

🧾 Step 3: JWT Payload Structure

The payload contains Aadhaar intent parameters:

Field	Meaning
txn	Transaction ID
i	Intent type
lang	Language code
sc	Share code bitmap
pop	Proof of possession flag
ch	Channel
m	Mode
ac	Auth code
sa	Sub AUA
cb	Callback URL
aud	Audience
iss	Issuer
ht	Holder name
aid	Aadhaar ID
asig	Aadhaar signature
jti	JWT unique ID

This payload is then signed:

jwt_token = jwt.encode(payload, SECRET_KEY, algorithm="RS256")


Result: A secure signed JWT.

🔄 Step 4: JWT to QR Encoding Process

The JWT is transformed into a QR safe numeric format.

Flow:
1️⃣ Convert JWT to ISO 8859 1 bytes
jwt_string.encode('ISO-8859-1')

2️⃣ Append delimiter byte (255)
data + bytes([255])


This marks the end of the data stream.

3️⃣ GZIP Compress
gzip.compress(data)


Reduces QR size.

4️⃣ Convert Byte Array to Big Integer
int.from_bytes(byte_array, byteorder='big')

5️⃣ Convert Big Integer to Base10 String
str(bigint)


This produces a purely numeric string suitable for QR encoding.

🔢 Output

The final QR value becomes:

https://maadhaar.com/getIntent?value=<base10string>


This URL is embedded inside the QR.

📷 Step 5: QR Code Generation

Using:

qrcode library
Pillow (PIL)


Configuration:

• Error correction level: High
• Box size: 10
• Border: 4
• Color: Black on white

The QR image is saved as:

qrcodessss.png

📦 Dependencies

Install required packages:

pip install pyjwt qrcode pillow

📁 Required Files

• rsaprivkey.pem (RSA private key)
• Python 3.8+

🔐 Security Notes

• Token expires in 5 minutes
• RS256 ensures asymmetric signing
• Private key must never be committed to version control
• Callback URL must be HTTPS in production

📊 What This Enables

This flow is useful for:

• Aadhaar App based credential sharing
• Offline QR based identity transfer
• Low internet rural verification
• Intent based app to app authentication

Given your work on Aadhaar App VC sharing, this aligns perfectly with QR based offline credential transfer flows.
