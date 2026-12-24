package com.balddeveloper.proteinfibertracker.ui;

import android.view.View;
import android.view.ViewGroup;
import android.view.LayoutInflater;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.balddeveloper.proteinfibertracker.R;
import com.balddeveloper.proteinfibertracker.data.FoodRepository;
import com.balddeveloper.proteinfibertracker.model.DailySummary;
import com.balddeveloper.proteinfibertracker.model.FoodItem;

import java.util.Locale;

/** Small shared presentation helpers. */
public final class UiUtils {

    private UiUtils() {
    }

    public static boolean showCatalogErrorIfNeeded(@NonNull View view, @NonNull FoodRepository repository) {
        try {
            repository.getFoods();
            return false;
        } catch (FoodRepository.CatalogLoadException e) {
            ViewGroup container = (ViewGroup) view;
            container.removeAllViews();
            LayoutInflater.from(container.getContext()).inflate(R.layout.view_catalog_error, container, true);
            return true;
        }
    }

    /** Formats grams without a trailing ".0" (19 -> "19", 19.5 -> "19.5"). */
    @NonNull
    public static String formatGrams(double grams) {
        if (grams == Math.rint(grams)) {
            return String.valueOf((long) grams);
        }
        return String.format(Locale.US, "%.1f", grams);
    }

    public static void loadFoodImage(@NonNull ImageView imageView, @NonNull FoodItem food) {
        int resId = imageView.getResources().getIdentifier(
                food.getIconName(), "drawable", imageView.getContext().getPackageName());
        if (resId != 0) {
            imageView.setImageResource(resId);
        } else {
            imageView.setImageDrawable(null);
        }
        imageView.setContentDescription(food.getName());
    }

    /** Fills the shared {@code view_summary_card} layout. */
    public static void bindSummaryCard(@NonNull View card, @NonNull DailySummary summary) {
        bindRow(card, R.id.protein_values, R.id.protein_progress, R.id.protein_remaining,
                summary.getProteinConsumedG(), summary.getProteinGoalG(), summary.getProteinRemainingG());
        bindRow(card, R.id.fiber_values, R.id.fiber_progress, R.id.fiber_remaining,
                summary.getFiberConsumedG(), summary.getFiberGoalG(), summary.getFiberRemainingG());
    }

    private static void bindRow(View card, int valuesId, int progressId, int remainingId,
                                double consumed, double goal, double remaining) {
        TextView values = card.findViewById(valuesId);
        LinearProgressIndicator progress = card.findViewById(progressId);
        TextView remainingView = card.findViewById(remainingId);

        values.setText(card.getContext().getString(R.string.summary_values,
                formatGrams(consumed), formatGrams(goal)));
        progress.setProgress(goal > 0 ? (int) Math.min(100, Math.round(consumed / goal * 100)) : 0);
        remainingView.setText(remaining > 0
                ? card.getContext().getString(R.string.summary_remaining, formatGrams(remaining))
                : card.getContext().getString(R.string.summary_goal_met));
    }
}
