package com.example.studynest.adapters;

import android.content.res.ColorStateList;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studynest.R;
import com.example.studynest.data.DateUtils;
import com.example.studynest.data.StudyTask;

import java.util.ArrayList;
import java.util.List;

/** RecyclerView adapter that binds StudyTask objects to item_task.xml cards. */
public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    public interface OnTaskActionListener {
        void onTaskClick(StudyTask task);
        void onTaskCheckedChanged(StudyTask task, boolean done);
    }

    private final List<StudyTask> tasks = new ArrayList<>();
    private final OnTaskActionListener listener;

    public TaskAdapter(OnTaskActionListener listener) {
        this.listener = listener;
    }

    public void setTasks(List<StudyTask> newTasks) {
        tasks.clear();
        tasks.addAll(newTasks);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        holder.bind(tasks.get(position));
    }

    @Override
    public int getItemCount() {
        return tasks.size();
    }

    /** Returns the colour used for a priority level (shared with the details screen). */
    public static int priorityColor(int priority) {
        switch (priority) {
            case StudyTask.PRIORITY_HIGH: return R.color.priority_high;
            case StudyTask.PRIORITY_MEDIUM: return R.color.priority_medium;
            default: return R.color.priority_low;
        }
    }

    class TaskViewHolder extends RecyclerView.ViewHolder {
        private final View priorityStrip;
        private final CheckBox cbDone;
        private final TextView tvTitle;
        private final TextView tvMeta;
        private final TextView tvDue;
        private final TextView tvPriority;

        TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            priorityStrip = itemView.findViewById(R.id.viewPriorityStrip);
            cbDone = itemView.findViewById(R.id.cbTaskDone);
            tvTitle = itemView.findViewById(R.id.tvTaskTitle);
            tvMeta = itemView.findViewById(R.id.tvTaskMeta);
            tvDue = itemView.findViewById(R.id.tvTaskDue);
            tvPriority = itemView.findViewById(R.id.tvTaskPriority);
        }

        void bind(StudyTask task) {
            int color = ContextCompat.getColor(itemView.getContext(), priorityColor(task.getPriority()));
            priorityStrip.setBackgroundColor(color);
            tvPriority.setText(task.getPriorityLabel());
            tvPriority.setBackgroundTintList(ColorStateList.valueOf(color));

            tvTitle.setText(task.getTitle());
            tvMeta.setText(itemView.getContext().getString(R.string.task_meta_fmt,
                    task.getCourseCode(), task.getType()));

            if (task.isDone()) {
                tvTitle.setPaintFlags(tvTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                tvDue.setText(R.string.status_completed);
                tvDue.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.success));
                itemView.setAlpha(0.6f);
            } else {
                tvTitle.setPaintFlags(tvTitle.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
                tvDue.setText(DateUtils.describe(task.getDueDate()));
                boolean overdue = DateUtils.daysUntil(task.getDueDate()) < 0;
                tvDue.setTextColor(ContextCompat.getColor(itemView.getContext(),
                        overdue ? R.color.priority_high : R.color.text_secondary));
                itemView.setAlpha(1f);
            }

            // Remove the old listener first so recycling a view does not fire it.
            cbDone.setOnCheckedChangeListener(null);
            cbDone.setChecked(task.isDone());
            cbDone.setOnCheckedChangeListener((button, checked) ->
                    listener.onTaskCheckedChanged(task, checked));

            itemView.setOnClickListener(v -> listener.onTaskClick(task));
        }
    }
}
