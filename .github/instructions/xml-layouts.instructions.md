---
applyTo: "**/res/layout/*.xml"
---
# Consistent XML Page Layout Standards
Apply the screen-anatomy guidance below to screen and fragment layouts where
appropriate, not to item rows or dialogs.
- **Root Container:** Use `androidx.constraintlayout.widget.ConstraintLayout` (or `androidx.coordinatorlayout.widget.CoordinatorLayout` when hosting a collapsing header/bottom sheet) for top-level screens. Use `@dimen/screen_padding` for outer screen padding.
- **Standardized Screen Anatomy (Top-to-Bottom):**
  1. **Header Bar:** Consistent screen title (`TextAppearance.Material3.HeadlineSmall`) + optional date switcher or action icon on the trailing edge.
  2. **Daily Summary Card (`MaterialCardView`):** Reuse the shared summary layout when displaying target, consumed, and remaining metrics.
  3. **Filter / Control Strip:** Use a horizontal `ChipGroup` or search bar when filtering is needed, with existing spacing resources.
  4. **Primary Content Area:** Constrain a `RecyclerView` between controls and the bottom edge; use `clipToPadding="false"` and existing padding resources.
- **Dimensions & Colors:** Reference `@dimen/...` and `@color/...` tokens instead of hardcoding hex values or arbitrary dp numbers. Enforce minimum `48dp` touch targets on all clickable cards and `+`/`-` buttons.
