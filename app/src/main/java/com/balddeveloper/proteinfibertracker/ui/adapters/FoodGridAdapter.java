package com.balddeveloper.proteinfibertracker.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.balddeveloper.proteinfibertracker.R;
import com.balddeveloper.proteinfibertracker.model.FoodItem;
import com.balddeveloper.proteinfibertracker.ui.UiUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Grid of food cards; tapping a card adds one serving. */
public final class FoodGridAdapter extends RecyclerView.Adapter<FoodGridAdapter.FoodViewHolder> {

    public interface OnFoodClickListener {
        void onFoodClick(@NonNull FoodItem food);
    }

    private final OnFoodClickListener listener;
    private List<FoodItem> foods = Collections.emptyList();
    private Map<String, Integer> quantities = Collections.emptyMap();

    public FoodGridAdapter(@NonNull OnFoodClickListener listener) {
        this.listener = listener;
    }

    public void setFoods(@NonNull List<FoodItem> newFoods) {
        foods = new ArrayList<>(newFoods);
        notifyDataSetChanged();
    }

    /** Today's quantities keyed by food id, shown as a badge on each card. */
    public void setQuantities(@NonNull Map<String, Integer> newQuantities) {
        quantities = new HashMap<>(newQuantities);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public FoodViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_food, parent, false);
        return new FoodViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FoodViewHolder holder, int position) {
        FoodItem food = foods.get(position);
        holder.name.setText(food.getName());
        holder.portion.setText(food.getPortion());
        holder.nutrients.setText(holder.itemView.getContext().getString(R.string.food_nutrients,
                food.getProteinDisplay(), food.getFiberDisplay()));
        UiUtils.loadFoodImage(holder.image, food);

        Integer quantity = quantities.get(food.getId());
        if (quantity != null && quantity > 0) {
            holder.inLog.setText(holder.itemView.getContext().getString(R.string.food_in_log, quantity));
            holder.inLog.setVisibility(View.VISIBLE);
        } else {
            holder.inLog.setVisibility(View.INVISIBLE);
        }
        holder.itemView.setOnClickListener(v -> listener.onFoodClick(food));
    }

    @Override
    public int getItemCount() {
        return foods.size();
    }

    static final class FoodViewHolder extends RecyclerView.ViewHolder {
        final ImageView image;
        final TextView name;
        final TextView portion;
        final TextView nutrients;
        final TextView inLog;

        FoodViewHolder(@NonNull View itemView) {
            super(itemView);
            image = itemView.findViewById(R.id.food_image);
            name = itemView.findViewById(R.id.food_name);
            portion = itemView.findViewById(R.id.food_portion);
            nutrients = itemView.findViewById(R.id.food_nutrients);
            inLog = itemView.findViewById(R.id.food_in_log);
        }
    }
}
