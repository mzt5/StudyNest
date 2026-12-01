package com.example.studynest.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studynest.R;
import com.example.studynest.data.Course;

import java.util.ArrayList;
import java.util.List;

/** RecyclerView adapter that binds Course objects to item_course.xml cards. */
public class CourseAdapter extends RecyclerView.Adapter<CourseAdapter.CourseViewHolder> {

    public interface OnCourseActionListener {
        void onCourseClick(Course course);
        void onCourseDelete(Course course);
    }

    private final List<Course> courses = new ArrayList<>();
    private final OnCourseActionListener listener;

    public CourseAdapter(OnCourseActionListener listener) {
        this.listener = listener;
    }

    public void setCourses(List<Course> newCourses) {
        courses.clear();
        courses.addAll(newCourses);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CourseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_course, parent, false);
        return new CourseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CourseViewHolder holder, int position) {
        holder.bind(courses.get(position));
    }

    @Override
    public int getItemCount() {
        return courses.size();
    }

    /** Holds the views of one course card so they are looked up only once. */
    class CourseViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvBadge;
        private final TextView tvName;
        private final TextView tvInstructor;
        private final TextView tvCounts;
        private final ImageButton btnDelete;

        CourseViewHolder(@NonNull View itemView) {
            super(itemView);
            tvBadge = itemView.findViewById(R.id.tvCourseBadge);
            tvName = itemView.findViewById(R.id.tvCourseName);
            tvInstructor = itemView.findViewById(R.id.tvCourseInstructor);
            tvCounts = itemView.findViewById(R.id.tvCourseCounts);
            btnDelete = itemView.findViewById(R.id.btnDeleteCourse);
        }

        void bind(Course course) {
            tvBadge.setText(course.getCode());   // auto-sized to fit the badge
            tvName.setText(course.getName());
            String instructor = course.getInstructor();
            tvInstructor.setText(instructor == null || instructor.isEmpty()
                    ? itemView.getContext().getString(R.string.no_instructor)
                    : itemView.getContext().getString(R.string.instructor_fmt, instructor));
            tvCounts.setText(itemView.getContext().getResources().getQuantityString(
                    R.plurals.course_task_count, course.getTaskCount(),
                    course.getTaskCount(), course.getPendingCount()));

            itemView.setOnClickListener(v -> listener.onCourseClick(course));
            btnDelete.setOnClickListener(v -> listener.onCourseDelete(course));
        }
    }
}
