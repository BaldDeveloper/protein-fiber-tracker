package com.balddeveloper.proteinfibertracker.ui.today;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;

import androidx.annotation.NonNull;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.balddeveloper.proteinfibertracker.R;
import com.balddeveloper.proteinfibertracker.model.DailyGoals;
import com.balddeveloper.proteinfibertracker.ui.UiUtils;

/** Dialog for editing the daily protein and fiber goals. */
public final class GoalsDialog {

    public interface OnGoalsSaved {
        void onGoalsSaved(double proteinG, double fiberG);
    }

    private GoalsDialog() {
    }

    /** Shows the goals editor; {@code onSave} receives validated positive grams. */
    public static void show(@NonNull Context context, @NonNull DailyGoals current, @NonNull OnGoalsSaved onSave) {
        View content = LayoutInflater.from(context).inflate(R.layout.dialog_goals, null);
        TextInputEditText proteinInput = content.findViewById(R.id.protein_goal_input);
        TextInputEditText fiberInput = content.findViewById(R.id.fiber_goal_input);
        TextInputLayout proteinLayout = content.findViewById(R.id.protein_goal_layout);
        TextInputLayout fiberLayout = content.findViewById(R.id.fiber_goal_layout);

        proteinInput.setText(UiUtils.formatGrams(current.getProteinG()));
        fiberInput.setText(UiUtils.formatGrams(current.getFiberG()));

        androidx.appcompat.app.AlertDialog dialog = new MaterialAlertDialogBuilder(context)
                .setTitle(R.string.goals_title)
                .setView(content)
                .setNegativeButton(R.string.action_cancel, null)
                .setPositiveButton(R.string.action_save, null)
                .create();

        // Override the click so the dialog stays open when input is invalid.
        dialog.setOnShowListener(d -> dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> {
                    double protein = parsePositive(proteinInput.getText());
                    double fiber = parsePositive(fiberInput.getText());
                    proteinLayout.setError(protein > 0 ? null : context.getString(R.string.goals_invalid));
                    fiberLayout.setError(fiber > 0 ? null : context.getString(R.string.goals_invalid));
                    if (protein > 0 && fiber > 0) {
                        dialog.dismiss();
                        onSave.onGoalsSaved(protein, fiber);
                    }
                }));
        dialog.show();
    }

    private static double parsePositive(CharSequence text) {
        try {
            double value = Double.parseDouble(String.valueOf(text).trim());
            return Double.isFinite(value) ? value : -1;
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
