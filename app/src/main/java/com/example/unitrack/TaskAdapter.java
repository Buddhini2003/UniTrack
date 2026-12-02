package com.example.unitrack;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.VH> {

    public interface Listener {
        void onEdit(Task t);
        void onDelete(Task t);
        void onDoneChanged(Task t, boolean done);
    }

    private List<Task> list;
    private final Listener listener;

    public TaskAdapter(List<Task> list, Listener listener) {
        this.list = list;
        this.listener = listener;
    }

    public void setData(List<Task> newList) {
        this.list = newList;
        notifyDataSetChanged();
    }

    static class VH extends RecyclerView.ViewHolder {
        CheckBox cbDone;
        TextView tvTitle, tvInfo;
        Button btnDelete;

        VH(@NonNull View v) {
            super(v);
            cbDone = v.findViewById(R.id.cbDone);
            tvTitle = v.findViewById(R.id.tvTitle);
            tvInfo = v.findViewById(R.id.tvInfo);
            btnDelete = v.findViewById(R.id.btnDelete);
        }
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_task, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Task t = list.get(position);
        h.tvTitle.setText(t.title);
        h.tvInfo.setText(t.type + " • " + t.subject + " • " + t.dueDate);

        if (t.done == 1) {
            h.tvTitle.setPaintFlags(h.tvTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        } else {
            h.tvTitle.setPaintFlags(h.tvTitle.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
        }

        h.cbDone.setOnCheckedChangeListener(null);
        h.cbDone.setChecked(t.done == 1);
        h.cbDone.setOnCheckedChangeListener((b, checked) -> listener.onDoneChanged(t, checked));

        h.itemView.setOnClickListener(v -> listener.onEdit(t));
        h.btnDelete.setOnClickListener(v -> listener.onDelete(t));
    }

    @Override
    public int getItemCount() {
        return list.size();
    }
}