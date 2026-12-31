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

All 6 service category icon circles share the unified soft-blue background (`#EFF6FF`) with primary blue icons (`#2563EB`) for a cohesive, calm, professional look.

## 2. Spacing & Corner Radii (`res/values/dimens.xml`)

- **4dp spacing grid:** `space_xs` (`4dp`) → `space_3xl` (`32dp`)
- **Rounded cards:** `radius_xl` (`20dp`) for service/featured cards, `radius_hero` (`24dp`) for the hero banner, `radius_pill` (`999dp`) for buttons, badges, and search bar
- **Touch targets:** minimum `48dp`

## 3. Typography & Components (`res/values/styles.xml`)

- **Text styles:** `Fixore.Text.Display` (`28sp`), `Headline` (`22sp`), `Title` (`18sp`), `Subtitle` (`16sp`), `Body` (`14sp`), `Caption` (`12sp`), `Badge` (`11sp` uppercase)
- **Cards:** `Fixore.Card` (rounded `20dp`, `1dp` light grey border, soft blue ripple)
- **Buttons:** `Fixore.Button.Primary` (pill primary blue), `Fixore.Button.Hero` (pill white w/ arrow icon), `Fixore.Button.HeroOutlined` (translucent white border pill), `Fixore.Button.Outlined`

## 4. Icons & Drawables (`res/drawable/`)

- **Shapes:** `bg_hero_gradient`, `bg_icon_circle`, `bg_pill_badge`, `bg_search_field`
- **Simple vector icons:** `ic_wrench`, `ic_search`, `ic_bell`, `ic_bolt`, `ic_water_drop`, `ic_ac_unit`, `ic_cleaning`, `ic_paint`, `ic_star`, `ic_arrow_forward`, `ic_home`, `ic_calendar`, `ic_person`
