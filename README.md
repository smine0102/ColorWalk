# ColorWalk 🎨

> **오늘의 색을 걷다** — 매일 하나의 색을 받아, 산책하며 그 색을 3×3 또는 4×4 프레임에 담아 모으는 앱입니다.

HTML/JS 프로토타입을 **Kotlin + Jetpack Compose + Material 3** 기반의 Android Studio 프로젝트로 옮긴 구현입니다.
프로토타입의 화면과 상태 저장·추첨·합성 로직을 기반으로 월별 콜라주와 업적을 확장했으며, 모바일 환경에 맞게 카메라/갤러리/갤러리 저장/SNS 공유를 네이티브로 연결했습니다.

---

## 1. 요구 사항

| 항목 | 값 |
| --- | --- |
| Android Studio | Ladybug (2024.2.1) 이상 권장 |
| JDK | 17 |
| Gradle | 8.9 (Wrapper 포함) |
| Android Gradle Plugin | 8.7.3 |
| Kotlin | 2.0.21 (Compose Compiler Plugin 포함) |
| compileSdk / targetSdk | 35 |
| minSdk | 26 (Android 8.0) |
| 패키지 | `com.colorwalk.app` |

---

## 2. Android Studio에서 여는 방법

1. Android Studio 실행 → **Open** (또는 *File > Open*)
2. 이 폴더(`ColorWalk`, `settings.gradle.kts` 가 있는 폴더)를 선택
3. Gradle Sync가 끝날 때까지 기다립니다. (첫 동기화 시 라이브러리를 내려받습니다)
4. 상단 실행 구성에서 `app` 을 선택하고 에뮬레이터 또는 실제 기기에서 **Run ▶**

> **참고**
> - `local.properties` 파일은 커밋되어 있지 않습니다. Android Studio가 SDK 경로를 자동으로 만들어 줍니다.
> - 처음 열 때 Gradle이 `gradle-8.9-bin.zip` 을 내려받으므로 네트워크 연결이 필요합니다.
> - 카메라 촬영과 갤러리 선택은 실제 기기에서 가장 자연스럽게 동작합니다. 에뮬레이터에서도 갤러리 선택은 사용할 수 있습니다.

---

## 3. 주요 기능

### 화면 A — 오늘의 컬러 (`RevealScreen`)
- 오늘 날짜와 손글씨 스타일의 `TODAY's COLOR` 타이틀
- **Check!** 버튼으로 오늘의 색을 확인하고 프레임 화면으로 이동
- 하단에 7일 여정 진행도(`0/7일 완료`) 또는 31색과 4×4 프레임 해금 안내 표시

### 화면 B — 3×3 / 4×4 프레임 (`FrameScreen`)
- 기본 7색을 모두 완성하면 31색과 4×4 프레임이 동시에 해금됩니다.
- 해금 후 두 프레임을 선택할 수 있으며, 사진을 보존합니다. 10장 이상 담은 프레임은 3×3으로 축소할 수 없습니다.
- 오늘의 색 이름과 색 점, 진행 상태 배지(`수집 중` / `오늘 완성됨 ✓`)
- 빈 칸은 오늘의 색 단색으로 표시 → 탭하면 **카메라 촬영 / 갤러리 선택** 선택창
- 사진이 들어간 칸을 탭하면 **칸 편집** 모달
  - 드래그로 위치 이동(팬), 슬라이더로 **1.0x ~ 2.5x** 확대
  - 재촬영/변경, 단색으로 비우기, 편집 완료
- **완성** 버튼 → 1080×1080 PNG 합성 후 **사진으로 저장 / SNS에 공유** 버튼 노출
- 같은 날 다시 완성하면 최신 이미지로 갱신됩니다.

### 화면 C — My Colors 포토북 (`MyColorsScreen`)
- 좌측 세로 스펙트럼 레일(해금된 색을 스펙트럼 순서로)
- 우측 벽돌 쌓기형 콜라주(홀수/짝수 카드가 좌우로 어긋나며 미세하게 회전)
- 카드를 탭하면 상세 모달 → 사진으로 저장 / SNS에 공유

### 화면 D — Goals (`AchievementsScreen`)
- 9가지 업적, 달성 별 표시, 진행률 및 달성 날짜

### Months of Color (`MonthScreen`)
- 31색 스펙트럼 위치에 월간 작품 배치, 없으면 견본색 표시
- 월별 조회, 이미지 저장 및 기본 SNS 공유
- Settings에서 실제 기록에 영향 없는 예시 컬렉션 미리보기

### 화면 E — Settings (`SettingsScreen`)
- 현재 진행 상태 요약(기준 날짜, 오늘의 컬러, 7일 달성도, 이번 달 등장 색 수, 누적 프레임 수)
- **개발 / 테스트 컨트롤**
  - `⏭ 다음 날로 시뮬레이션 (+1일)`
  - `🔓 31색 + 4×4 즉시 해금하기`
  - `🧱 현재 색상에 샘플 벽돌 카드 추가`
  - `🗑 모든 데이터 초기화 (첫 실행 상태)`

### 공통
- 좌측 `ModalNavigationDrawer`: `My Colors` / `Months of Color` / `Goals` + `Settings`
- 상단 앱바: 햄버거 메뉴 · `ColorWalk` 로고 · 현재 날짜

---

## 4. 색상 추첨 로직

1. **1단계 — 기본 7색 여정**
   기본 7색(**빨·주·노·초·파·보·흰**) 중 아직 완성하지 않은 색에서 중복 없이 랜덤 배정됩니다.
   하루에 한 색, `완성` 버튼을 누르면 그날이 1일로 인정됩니다.
2. **2단계 — 31색 전체 해금**
   기본 7색을 모두 완성하면 31색 전체와 4×4 프레임이 동시에 해금됩니다.
3. **3단계 — 달력 월 기준 순환**
   해금 이후에는 **달력 월(YYYY-MM)** 기준으로 그 달에 아직 등장하지 않은 색 중에서 랜덤 배정합니다.
   월이 바뀌면 사용 목록이 초기화되며, 모든 색이 소진되면 목록을 리셋해 다시 순환합니다.

날짜가 바뀌면(`YYYY-MM-DD` 기준) 선택한 프레임이 비워지고 오늘의 색이 새로 추첨됩니다.
앱이 다시 활성화될 때도 날짜 경계를 다시 확인합니다.

---

## 5. 프로젝트 구조

```
ColorWalk/
├── settings.gradle.kts
├── build.gradle.kts
├── gradle.properties
├── gradle/wrapper/…                 # Gradle 8.9 Wrapper
└── app/
    ├── build.gradle.kts
    ├── proguard-rules.pro
    └── src/main/
        ├── AndroidManifest.xml
        ├── java/com/colorwalk/app/
        │   ├── MainActivity.kt
        │   ├── data/
        │   │   ├── ColorPalette.kt        # COLOR_PALETTE (31색, 스펙트럼 순서)
        │   │   ├── ColorWalkState.kt      # CellData / CompletedCard / ColorWalkState
        │   │   └── ColorWalkRepository.kt # SharedPreferences + org.json, 날짜 경계·추첨·완성 로직
        │   ├── image/
        │   │   ├── ImageDecoding.kt       # 메모리 고려 비트맵 디코딩
        │   │   ├── ImageStore.kt          # 내부 저장소 사진/합성 이미지 파일 관리, EXIF 회전 보정
        │   │   ├── CanvasCompositor.kt    # 1080×1080 PNG 합성
        │   │   └── MediaExporter.kt       # 갤러리(MediaStore) 저장 / FileProvider 공유
        │   └── ui/
        │       ├── ColorWalkRoot.kt       # Scaffold + Drawer + 화면 전환 + 토스트
        │       ├── ColorWalkViewModel.kt  # 상태와 액션
        │       ├── screens/               # Reveal / Frame / MyColors / Achievements / Settings
        │       ├── components/            # 파일 이미지 로더, 토스트, 드로어, 상세 모달, 저장 권한 헬퍼
        │       └── theme/                 # Color / Type(손글씨 폰트) / Theme
        └── res/
            ├── values/                    # strings, colors, themes
            ├── xml/file_paths.xml         # FileProvider 경로
            ├── font/caveat.ttf            # 손글씨 타이틀 폰트
            ├── drawable/ic_launcher_foreground.xml
            └── mipmap-anydpi-v26/         # 적응형 런처 아이콘
```

### 데이터 저장 위치
| 데이터 | 위치 |
| --- | --- |
| 앱 상태(JSON) | `SharedPreferences` (`colorwalk_app_state_v1`) |
| 촬영/선택한 사진 | 앱 내부 저장소 `files/photos/` (최대 1440px JPEG) |
| 완성된 프레임 | 앱 내부 저장소 `files/composites/{날짜}_{색상id}.png` |
| 갤러리 저장 | `Pictures/ColorWalk` (MediaStore) |
| 공유 | `cache/shared/` → `FileProvider` |

프로토타입이 `localStorage` 에 base64 문자열로 이미지를 저장했던 부분은,
Android 에서는 내부 저장소 파일 경로만 상태에 기록하는 방식으로 바꿨습니다.
(SharedPreferences 크기 한계를 피하고 메모리 사용을 줄이기 위함)

---

## 6. 권한 및 파일 공유

- **카메라**: 별도의 `CAMERA` 권한 없이 시스템 카메라 앱(`ACTION_IMAGE_CAPTURE` + `FileProvider`)을 사용합니다.
- **갤러리 선택**: Android Photo Picker(`PickVisualMedia`)를 사용하므로 저장소 권한이 필요 없습니다.
- **갤러리 저장**: Android 10(Q) 이상은 권한이 필요 없고, Android 8~9 에서만 `WRITE_EXTERNAL_STORAGE`(maxSdkVersion=28)를 요청합니다.
- **SNS 공유**: `FileProvider`(`${applicationId}.fileprovider`) + `Intent.ACTION_SEND`.

---

## 7. 사용한 외부 리소스

- **Caveat** (Google Fonts, SIL Open Font License 1.1) — 손글씨 타이틀용. 라이선스 전문은 [`LICENSES/Caveat-OFL.txt`](LICENSES/Caveat-OFL.txt) 참고.
- 그 외 아이콘은 `androidx.compose.material:material-icons-extended`, UI는 Jetpack Compose + Material 3 기본 컴포넌트만 사용합니다.
