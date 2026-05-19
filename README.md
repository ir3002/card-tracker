# 결제일 가계부 — 안드로이드 APK 프로젝트

카드사별 결제일(이용기간)에 맞춰 월별 사용금액을 묶어 보여주는 안드로이드 앱입니다.
HTML로 만든 앱을 안드로이드 **WebView**로 감싼 구조라, 한 번 빌드하면 일반 APK처럼 설치·사용됩니다.

---

## 📦 APK 받는 방법 — 두 가지 중 택1

### 방법 A. GitHub Actions (아무것도 설치할 필요 없음) ✅ 추천

PC에 안드로이드 스튜디오를 깔지 않고, GitHub가 클라우드에서 APK를 빌드해 줍니다.

1. github.com 에 로그인 → 새 저장소(repository) 생성
2. 이 폴더(`CardTracker`)의 **모든 파일**을 그 저장소에 업로드
   (웹에서 "Add file → Upload files"로 폴더째 끌어다 놓아도 됩니다)
3. 저장소 상단 **Actions** 탭 → `Build APK` 워크플로 → **Run workflow** 클릭
   (푸시하면 자동 실행되기도 합니다)
4. 5~7분 뒤 빌드 완료 → 실행 결과 화면 아래 **Artifacts**의 `card-tracker-apk` 다운로드
5. 압축을 풀면 `app-debug.apk` — 이게 설치 파일입니다

### 방법 B. 안드로이드 스튜디오 (PC에 설치돼 있다면)

1. [Android Studio](https://developer.android.com/studio) 실행 → **Open** → 이 `CardTracker` 폴더 선택
2. 첫 동기화(Gradle Sync) 시 필요한 도구를 자동으로 내려받습니다 (몇 분 소요)
3. 상단 메뉴 **Build → Build App Bundle(s) / APK(s) → Build APK(s)**
4. 완료 알림의 **locate** 클릭 → `app/build/outputs/apk/debug/app-debug.apk`

---

## 📲 폰에 설치하기

1. 만들어진 `app-debug.apk` 를 휴대폰으로 옮깁니다 (USB·메신저·드라이브 등)
2. 파일을 탭 → "이 출처의 앱 설치 허용"을 켜라는 안내가 나오면 허용
3. 설치 후 **결제일 가계부** 앱이 생성됩니다

> `app-debug.apk`는 디버그 서명된 파일이라 본인 폰에 바로 설치·사용할 수 있습니다.
> 구글 플레이에 정식 등록하려면 별도의 릴리스 서명(keystore)이 필요합니다.

---

## 🗂 프로젝트 구조

```
CardTracker/
├─ app/
│  ├─ build.gradle                  앱 모듈 설정 (패키지명·SDK 버전 등)
│  └─ src/main/
│     ├─ AndroidManifest.xml         권한·액티비티 선언
│     ├─ assets/index.html           ← 실제 앱 (HTML/CSS/JS, 여기만 고치면 화면이 바뀝니다)
│     ├─ java/.../MainActivity.kt    WebView로 위 HTML을 띄우는 코드
│     └─ res/                        앱 이름·색상·아이콘
├─ .github/workflows/build-apk.yml   GitHub 자동 빌드 설정
├─ optional-sms/                     [선택] 문자 자동 수신 기능 (INTEGRATION.md 참고)
└─ build.gradle, settings.gradle …   프로젝트 빌드 설정
```

## ✏️ 자주 바꾸는 것

| 바꾸고 싶은 것 | 수정할 파일 |
|---|---|
| 앱 화면·기능 | `app/src/main/assets/index.html` |
| 앱 이름 | `app/src/main/res/values/strings.xml` |
| 앱 색상·아이콘 배경 | `res/values/colors.xml`, `res/drawable/ic_launcher_foreground.xml` |
| 패키지명(앱 고유 ID) | `app/build.gradle`의 `applicationId`, `namespace` |

## 🔔 문자 자동 수신 (선택)

기본 앱은 '문자 인식' 탭에 결제 문자를 **붙여넣어** 인식합니다.
문자가 오면 **자동으로** 기록되게 하려면 `optional-sms/INTEGRATION.md` 를 따라 적용하세요.
(문자 권한이 필요하며, 본인 사용 목적엔 문제없지만 플레이스토어 정식 등록은 심사가 까다롭습니다.)

## ⚠️ 알아둘 점

- 데이터는 휴대폰 안(WebView localStorage)에만 저장됩니다. 앱을 삭제하면 함께 지워집니다.
  → 백업이 필요하면 앱 안의 ⋯ 메뉴에서 **CSV 내보내기**를 쓰세요.
- 글꼴은 인터넷에서 불러옵니다. 오프라인이면 시스템 기본 글꼴로 표시됩니다(기능엔 지장 없음).
- 빌드 환경: AGP 8.5.2 / Gradle 8.7 / Kotlin 1.9.24 / JDK 17 / minSdk 26(안드로이드 8.0+).
