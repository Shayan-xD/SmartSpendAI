# Deployment

How to host the backend and build the Android app for it. Local development needs none of this; see the [README](README.md#getting-started).

## 1. Create a PostgreSQL database

Create an empty database with any PostgreSQL host and note its host, port, name, user and password. Don't reuse your local development database: it contains demo users, and the app refuses to start on it in production.

## 2. Create a signing key

This key signs the login tokens. Use a new one, not your local one. Keep the output private.

```bash
openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:2048 -out prod_private_key.pem
base64 -w0 prod_private_key.pem
```

Run it outside the repository. The second command prints the key on one line, ready for `JWT_PRIVATE_KEY`.

## 3. Set the environment variables

| Variable | Required | Value |
| --- | --- | --- |
| `SPRING_PROFILES_ACTIVE` | Yes | `prod`. The Docker image already sets it |
| `DB_URL` | Yes | `jdbc:postgresql://HOST:PORT/NAME`. Add `?sslmode=require` if the host needs SSL. A `postgres://user:pass@...` address does not work |
| `DB_USERNAME` | Yes | Database user |
| `DB_PASSWORD` | Yes | Database password |
| `GROQ_API_KEY` | Yes | Key from [console.groq.com](https://console.groq.com) |
| `JWT_PRIVATE_KEY` | Yes | The line from step 2. PEM text also works |
| `JWT_PUBLIC_KEY` | No | Worked out from the private key when empty |
| `CORS_ALLOWED_ORIGINS` | No | Website addresses allowed to call the API, separated by commas. The mobile app doesn't need it |
| `PORT` | No | Port to listen on, 8080 by default. Many hosts set it for you |

If a required value is missing, the app stops at startup and names it in the log.

## 4. Deploy the backend

With Docker, from `Backend/smart-spend`:

```bash
docker build -t smartspend-api .
docker run -p 8080:8080 --env-file prod.env smartspend-api
```

Or as a jar (Java 21):

```bash
mvn clean package -DskipTests
java -jar target/smart-spend-0.0.1-SNAPSHOT.jar
```

Flyway creates the tables and categories on the first start. No users are created.

## 5. Check it

`https://YOUR-BACKEND/actuator/health` should answer `{"status":"UP"}`. Use this path for the host's health check. The address must be HTTPS, because release builds of the app block plain HTTP.

## 6. Point the app at it

In `Frontend/smartspend/src/config.js`, set `PROD_URL` to the backend address, without a slash at the end. Debug builds keep using `localhost`.

## 7. Create a release keystore (once)

Run this in a folder outside the repository, and back the file up. Without it you can't publish updates to the same app.

```bash
keytool -genkeypair -v -storetype PKCS12 -keystore smartspend-release.keystore -alias smartspend -keyalg RSA -keysize 2048 -validity 10000
```

Then add these lines to your personal `~/.gradle/gradle.properties` (on Windows `C:\Users\YOU\.gradle\gradle.properties`), not the one in the project. Use forward slashes in the path:

```properties
SMARTSPEND_UPLOAD_STORE_FILE=C:/keys/smartspend-release.keystore
SMARTSPEND_UPLOAD_KEY_ALIAS=smartspend
SMARTSPEND_UPLOAD_STORE_PASSWORD=your-password
SMARTSPEND_UPLOAD_KEY_PASSWORD=your-password
```

Without them, release builds are signed with the debug key, which is only good for a quick try.

## 8. Build the APK

Raise `version` in `Frontend/smartspend/package.json` and `versionCode` in `android/app/build.gradle` for every release. Then, from `Frontend/smartspend/android`:

```bash
./gradlew assembleRelease
```

The APK is `app/build/outputs/apk/release/app-release.apk`.

## 9. Install it

```bash
adb install -r app/build/outputs/apk/release/app-release.apk
```

If a debug build is already on the phone, Android refuses the different signature. Remove it first with `adb uninstall com.smartspend`.
