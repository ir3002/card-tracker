# 선택 기능: 문자 자동 수신

이 폴더의 파일을 적용하면, 카드 결제 문자가 오면 앱이 **자동으로** 사용내역에 기록합니다.
(기본 앱에서는 '문자 인식' 탭에 직접 붙여넣는 방식까지만 동작합니다.)

> ⚠️ 주의
> - 문자 권한(`RECEIVE_SMS`)을 쓰는 앱은 **구글 플레이 정식 등록 심사가 매우 까다롭습니다.**
>   본인 사용·사이드로드(직접 설치) 용도라면 문제없습니다.
> - 문자 양식은 카드사마다 달라 인식이 100%는 아닙니다. 인식 안 된 문자는 직접 입력하세요.

## 적용 방법 (4단계)

### 1. 파일 복사
`SmsReceiver.kt` 를 다음 위치로 복사합니다.
```
app/src/main/java/com/cardtracker/app/SmsReceiver.kt
```

### 2. 매니페스트 수정
`app/src/main/AndroidManifest.xml` 의 `<manifest>` 안, 기존 `<uses-permission>` 아래에 추가:
```xml
<uses-permission android:name="android.permission.RECEIVE_SMS" />
```
그리고 `<application>` 안 (`<activity>` 아래)에 리시버를 추가:
```xml
<receiver
    android:name=".SmsReceiver"
    android:exported="true"
    android:permission="android.permission.BROADCAST_SMS">
    <intent-filter>
        <action android:name="android.provider.Telephony.SMS_RECEIVED" />
    </intent-filter>
</receiver>
```

### 3. MainActivity 수정
`MainActivity.kt` 에 아래 두 부분을 추가합니다.

(a) 파일 상단 import 에 추가:
```kotlin
import android.Manifest
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import org.json.JSONObject
```

(b) `onCreate` 마지막 줄에 권한 요청 추가:
```kotlin
if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECEIVE_SMS)
        != PackageManager.PERMISSION_GRANTED) {
    ActivityCompat.requestPermissions(
        this, arrayOf(Manifest.permission.RECEIVE_SMS), 100
    )
}
```

(c) `MainActivity` 클래스 안에 `onResume` 함수를 추가 — 앱이 다시 열릴 때 대기 중인 문자를 가져옵니다:
```kotlin
override fun onResume() {
    super.onResume()
    val prefs = getSharedPreferences(SmsReceiver.PREFS, MODE_PRIVATE)
    val queue = prefs.getString(SmsReceiver.KEY_QUEUE, "[]") ?: "[]"
    if (queue != "[]") {
        // JSON 배열 문자열을 JS 문자열 리터럴로 안전하게 감싸 전달
        val arg = JSONObject.quote(queue)
        webView.evaluateJavascript("window.importSms && importSms($arg)", null)
        prefs.edit().putString(SmsReceiver.KEY_QUEUE, "[]").apply()
    }
}
```

### 4. 빌드 후 첫 실행
앱을 처음 켜면 문자 권한을 묻습니다. **허용**을 누르세요.
이후 카드 결제 문자가 오면 → 다음에 앱을 열 때 자동으로 내역이 추가됩니다.

## 동작 방식
1. 문자 도착 → `SmsReceiver` 가 카드 문자만 골라 대기열에 저장
2. 앱을 열면 `onResume` 이 대기열을 읽어 WebView 의 `importSms()` 호출
3. `importSms()` 가 기존 `parseSMS()` 로직으로 금액·카드사·가맹점을 분석해 내역 등록

카드사가 문자에 표기되면 같은 이름이 들어간 카드로, 없으면 첫 번째 카드로 분류됩니다.
