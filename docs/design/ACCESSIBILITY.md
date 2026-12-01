# Accessibility (a11y)

## Overview

**Track Expense** is designed to be accessible to all users, including those with visual, auditory,
or motor impairments.

---

## Implementation Guidelines

- **Content Descriptions**: All icons and image components (`Coil` image loaders, vector drawables)
  provide descriptive `contentDescription` parameters.
- **Touch Targets**: Interactive UI components adhere to minimum touch target sizes (48dp x 48dp).
- **Semantics**: Custom Compose components use accessibility semantics (`Modifier.semantics`) for
  screen readers (TalkBack).
- **Scalable Typography**: Material 3 text styles respect system font scaling preferences.
