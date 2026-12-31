# Fixora — Design System

Clean, modern, professional **blue, white, and light grey** Material 3 design system (pure XML) for **Fixora** (`com.fixora.app`), with automatic **Light** and **Dark** mode support.

## 1. Color Palette (`res/values/colors.xml` & `res/values-night/colors.xml`)

| Token | Light | Dark | Usage |
|---|---|---|---|
| `brand_primary` | `#2563EB` | `#60A5FA` | Primary buttons, icons, highlights |
| `brand_primary_dark` | `#1D4ED8` | `#3B82F6` | Hero gradient start, pressed state |
| `brand_primary_soft` | `#EFF6FF` | `#172554` | Unified icon circle backgrounds |
| `brand_primary_container` | `#DBEAFE` | `#1E3A8A` | Ripples and soft badges |
| `surface_bg` | `#F3F4F6` | `#0F172A` | Light grey / dark slate screen canvas |
| `card_bg` | `#FFFFFF` | `#1E293B` | Rounded white / dark card surfaces |
| `card_stroke` | `#E5E7EB` | `#334155` | Subtle card & search borders |
| `text_primary` | `#111827` | `#F8FAFC` | Titles, prices, headings |
| `text_secondary` | `#6B7280` | `#94A3B8` | Supporting labels & descriptions |
| `text_hint` | `#9CA3AF` | `#64748B` | Search placeholder & subtle hints |

## 2. Brand Logo, App Icons & Splash Screen

- **Brand Mark:** Geometric Fixora **F** monogram with precision verification dot
  - `res/drawable/ic_fixora_logo.xml` (primary blue mark on light surfaces)
  - `res/drawable/ic_fixora_logo_white.xml` (white mark on blue surfaces)
  - `res/drawable/bg_logo_badge.xml` (white rounded square badge, `28dp` radius)
- **Adaptive App Icon (API 26+):** `mipmap-anydpi-v26/ic_launcher.xml` & `ic_launcher_round.xml` using:
  - `ic_launcher_background.xml` (diagonal blue gradient `#1D4ED8` → `#3B82F6` with sheen)
  - `ic_launcher_foreground.xml` (white monogram centered inside 66dp safe zone)
  - `ic_launcher_monochrome.xml` (Android 13+ themed icon layer)
- **Legacy App Icons (API 24–25):** Matching PNGs in `mipmap-mdpi` through `mipmap-xxxhdpi` (square rounded & circular variants)
- **Splash Screen:** `SplashActivity` (`Theme.Fixora.Splash`, `activity_splash.xml`, `bg_splash_gradient.xml`) with smooth fade/scale-in monogram animation transitioning to `MainActivity` after `1200ms`.

## 3. Spacing, Corner Radii & Typography

- **4dp spacing grid:** `space_xs` (`4dp`) → `space_3xl` (`32dp`)
- **Rounded cards:** `radius_xl` (`20dp`), hero banner `radius_hero` (`24dp`), pill controls `radius_pill` (`999dp`)
- **Text styles (`styles.xml`):** `Fixore.Text.Display`, `Headline`, `Title`, `Subtitle`, `Body`, `Caption`, `Badge`
- **Button styles (`styles.xml`):** `Fixore.Button.Primary`, `Outlined`, `Text`, `Danger`, `Hero`, `HeroOutlined`
- **Card styles (`styles.xml`):** `Fixore.Card`, `Fixore.Card.Elevated`, `Fixore.Card.SoftBlue`
- **Text field styles (`styles.xml`):** `Fixore.TextInputLayout`, `Fixore.TextInputEditText`

## 4. Reusable Components (`res/layout/` & `com.fixora.app.ui.components`)

| Component | XML Layout | Java Helper |
|---|---|---|
| Primary / Outlined Buttons | `component_primary_button.xml`, `component_outlined_button.xml` | — |
| Text & Password Fields | `component_text_field.xml`, `component_password_field.xml` | `TextFieldHelper` |
| Service & Menu Row Cards | `component_service_card.xml`, `component_menu_row.xml` | — |
| Inline & Modal Loading | `view_loading.xml`, `view_loading_dialog.xml` | `LoadingDialog` |
| Alert & Confirm Dialogs | `dialog_fixora.xml` | `FixoraDialog` |
| Empty State View | `view_empty_state.xml` | `EmptyStateHelper` |

## 5. Complete Vector Icon Set (`res/drawable/`, 24dp grid)

- **Navigation & Actions:** `ic_home`, `ic_wrench`, `ic_calendar`, `ic_person`, `ic_search`, `ic_bell`, `ic_arrow_forward`, `ic_arrow_back`, `ic_chevron_right`, `ic_add`, `ic_filter`, `ic_edit`, `ic_settings`, `ic_logout`
- **Service Categories:** `ic_bolt`, `ic_water_drop`, `ic_ac_unit`, `ic_cleaning`, `ic_paint`, `ic_star`
- **Forms, Status & Support:** `ic_email`, `ic_lock`, `ic_phone`, `ic_location`, `ic_clock`, `ic_check_circle`, `ic_cancel`, `ic_info`, `ic_support`, `ic_shield`, `ic_credit_card`
