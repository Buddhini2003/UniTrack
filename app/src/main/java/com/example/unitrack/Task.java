package com.example.unitrack;

public class Task {
    public static final String[] SUBJECTS = {
            "Web Design", "DSA", "Statistics",
            "2D Graphic Design", "Digital Journalism", "Other"
    };

    public int id;
    public String title;
    public String subject;
    public String type;
    public String dueDate;   // yyyy-MM-dd
    public int reminder;     // 0=none, 1=due day 8AM, 2=1 day before 8AM, 3=test 1 min
    public int done;         // 0 or 1

    public Task(int id, String title, String subject, String type,
                String dueDate, int reminder, int done) {
        this.id = id;
        this.title = title;
        this.subject = subject;
        this.type = type;
        this.dueDate = dueDate;
        this.reminder = reminder;
        this.done = done;
    }
}