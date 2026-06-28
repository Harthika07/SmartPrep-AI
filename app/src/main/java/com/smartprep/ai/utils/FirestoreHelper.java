package com.smartprep.ai.utils;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.smartprep.ai.models.ChatMessage;
import com.smartprep.ai.models.DistractionEntry;
import com.smartprep.ai.models.MoodEntry;
import com.smartprep.ai.models.PlacementScore;
import com.smartprep.ai.models.Subject;
import com.smartprep.ai.models.Task;
import com.smartprep.ai.models.VivaQuestion;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FirestoreHelper {
    private static FirestoreHelper instance;
    private final FirebaseFirestore db;
    private final FirebaseAuth auth;

    public interface FirestoreCallback<T> {
        void onSuccess(T result);
        void onError(String error);
    }

    public interface FirestoreListCallback<T> {
        void onSuccess(List<T> result);
        void onError(String error);
    }

    private FirestoreHelper() {
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
    }

    public static synchronized FirestoreHelper getInstance() {
        if (instance == null) {
            instance = new FirestoreHelper();
        }
        return instance;
    }

    private String getUserId() {
        if (auth.getCurrentUser() != null) {
            return auth.getCurrentUser().getUid();
        }
        return null;
    }

    private String userCollection(String collection) {
        String uid = getUserId();
        if (uid == null) return null;
        return "users/" + uid + "/" + collection;
    }

    // --- Subject ---

    public void saveSubject(Subject subject, FirestoreCallback<String> callback) {
        String path = userCollection("subjects");
        if (path == null) {
            callback.onError("Not authenticated");
            return;
        }
        Map<String, Object> data = subjectToMap(subject);
        if (subject.getId() != null) {
            db.collection(path).document(subject.getId())
                    .set(data)
                    .addOnSuccessListener(aVoid -> callback.onSuccess(subject.getId()))
                    .addOnFailureListener(e -> callback.onError(e.getMessage()));
        } else {
            db.collection(path).add(data)
                    .addOnSuccessListener(ref -> callback.onSuccess(ref.getId()))
                    .addOnFailureListener(e -> callback.onError(e.getMessage()));
        }
    }

    public void getSubjects(FirestoreListCallback<Subject> callback) {
        String path = userCollection("subjects");
        if (path == null) {
            callback.onError("Not authenticated");
            return;
        }
        db.collection(path).get()
                .addOnSuccessListener(snapshots -> {
                    List<Subject> list = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : snapshots) {
                        Subject s = mapToSubject(doc);
                        list.add(s);
                    }
                    callback.onSuccess(list);
                })
                .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    public void deleteSubject(String id, FirestoreCallback<Void> callback) {
        String path = userCollection("subjects");
        if (path == null) {
            callback.onError("Not authenticated");
            return;
        }
        db.collection(path).document(id).delete()
                .addOnSuccessListener(aVoid -> callback.onSuccess(null))
                .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    // --- Task ---

    public void saveTask(Task task, FirestoreCallback<String> callback) {
        String path = userCollection("tasks");
        if (path == null) {
            callback.onError("Not authenticated");
            return;
        }
        Map<String, Object> data = taskToMap(task);
        if (task.getId() != null) {
            db.collection(path).document(task.getId())
                    .set(data)
                    .addOnSuccessListener(aVoid -> callback.onSuccess(task.getId()))
                    .addOnFailureListener(e -> callback.onError(e.getMessage()));
        } else {
            db.collection(path).add(data)
                    .addOnSuccessListener(ref -> callback.onSuccess(ref.getId()))
                    .addOnFailureListener(e -> callback.onError(e.getMessage()));
        }
    }

    public void getTasks(FirestoreListCallback<Task> callback) {
        String path = userCollection("tasks");
        if (path == null) {
            callback.onError("Not authenticated");
            return;
        }
        db.collection(path).get()
                .addOnSuccessListener(snapshots -> {
                    List<Task> list = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : snapshots) {
                        list.add(mapToTask(doc));
                    }
                    callback.onSuccess(list);
                })
                .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    public void getTasksByDate(String date, FirestoreListCallback<Task> callback) {
        String path = userCollection("tasks");
        if (path == null) {
            callback.onError("Not authenticated");
            return;
        }
        db.collection(path).whereEqualTo("date", date).get()
                .addOnSuccessListener(snapshots -> {
                    List<Task> list = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : snapshots) {
                        list.add(mapToTask(doc));
                    }
                    callback.onSuccess(list);
                })
                .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    public void updateTaskStatus(String taskId, String status, FirestoreCallback<Void> callback) {
        String path = userCollection("tasks");
        if (path == null) {
            callback.onError("Not authenticated");
            return;
        }
        Map<String, Object> updates = new HashMap<>();
        updates.put("status", status);
        db.collection(path).document(taskId).update(updates)
                .addOnSuccessListener(aVoid -> callback.onSuccess(null))
                .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    // --- MoodEntry ---

    public void saveMoodEntry(MoodEntry entry, FirestoreCallback<String> callback) {
        String path = userCollection("moods");
        if (path == null) {
            callback.onError("Not authenticated");
            return;
        }
        Map<String, Object> data = moodToMap(entry);
        db.collection(path).add(data)
                .addOnSuccessListener(ref -> callback.onSuccess(ref.getId()))
                .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    public void getMoodEntries(FirestoreListCallback<MoodEntry> callback) {
        String path = userCollection("moods");
        if (path == null) {
            callback.onError("Not authenticated");
            return;
        }
        db.collection(path).orderBy("timestamp").get()
                .addOnSuccessListener(snapshots -> {
                    List<MoodEntry> list = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : snapshots) {
                        list.add(mapToMood(doc));
                    }
                    callback.onSuccess(list);
                })
                .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    public void getMoodByDate(String date, FirestoreListCallback<MoodEntry> callback) {
        String path = userCollection("moods");
        if (path == null) {
            callback.onError("Not authenticated");
            return;
        }
        db.collection(path).whereEqualTo("date", date).get()
                .addOnSuccessListener(snapshots -> {
                    List<MoodEntry> list = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : snapshots) {
                        list.add(mapToMood(doc));
                    }
                    callback.onSuccess(list);
                })
                .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    // --- VivaQuestion ---

    public void saveVivaQuestion(VivaQuestion question, FirestoreCallback<String> callback) {
        String path = userCollection("viva");
        if (path == null) {
            callback.onError("Not authenticated");
            return;
        }
        Map<String, Object> data = vivaToMap(question);
        if (question.getId() != null) {
            db.collection(path).document(question.getId())
                    .set(data)
                    .addOnSuccessListener(aVoid -> callback.onSuccess(question.getId()))
                    .addOnFailureListener(e -> callback.onError(e.getMessage()));
        } else {
            db.collection(path).add(data)
                    .addOnSuccessListener(ref -> callback.onSuccess(ref.getId()))
                    .addOnFailureListener(e -> callback.onError(e.getMessage()));
        }
    }

    public void getVivaQuestions(FirestoreListCallback<VivaQuestion> callback) {
        String path = userCollection("viva");
        if (path == null) {
            callback.onError("Not authenticated");
            return;
        }
        db.collection(path).get()
                .addOnSuccessListener(snapshots -> {
                    List<VivaQuestion> list = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : snapshots) {
                        list.add(mapToViva(doc));
                    }
                    callback.onSuccess(list);
                })
                .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    // --- DistractionEntry ---

    public void saveDistractionEntry(DistractionEntry entry, FirestoreCallback<String> callback) {
        String path = userCollection("distractions");
        if (path == null) {
            callback.onError("Not authenticated");
            return;
        }
        Map<String, Object> data = distractionToMap(entry);
        db.collection(path).add(data)
                .addOnSuccessListener(ref -> callback.onSuccess(ref.getId()))
                .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    public void getDistractionEntries(FirestoreListCallback<DistractionEntry> callback) {
        String path = userCollection("distractions");
        if (path == null) {
            callback.onError("Not authenticated");
            return;
        }
        db.collection(path).get()
                .addOnSuccessListener(snapshots -> {
                    List<DistractionEntry> list = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : snapshots) {
                        list.add(mapToDistraction(doc));
                    }
                    callback.onSuccess(list);
                })
                .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    // --- PlacementScore ---

    public void savePlacementScore(PlacementScore score, FirestoreCallback<String> callback) {
        String path = userCollection("placement");
        if (path == null) {
            callback.onError("Not authenticated");
            return;
        }
        Map<String, Object> data = placementToMap(score);
        if (score.getId() != null) {
            db.collection(path).document(score.getId())
                    .set(data)
                    .addOnSuccessListener(aVoid -> callback.onSuccess(score.getId()))
                    .addOnFailureListener(e -> callback.onError(e.getMessage()));
        } else {
            db.collection(path).add(data)
                    .addOnSuccessListener(ref -> callback.onSuccess(ref.getId()))
                    .addOnFailureListener(e -> callback.onError(e.getMessage()));
        }
    }

    public void getPlacementScores(FirestoreListCallback<PlacementScore> callback) {
        String path = userCollection("placement");
        if (path == null) {
            callback.onError("Not authenticated");
            return;
        }
        db.collection(path).get()
                .addOnSuccessListener(snapshots -> {
                    List<PlacementScore> list = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : snapshots) {
                        list.add(mapToPlacement(doc));
                    }
                    callback.onSuccess(list);
                })
                .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    // --- ChatMessage ---

    public void saveChatMessage(ChatMessage message, FirestoreCallback<String> callback) {
        String path = userCollection("chat");
        if (path == null) {
            callback.onError("Not authenticated");
            return;
        }
        Map<String, Object> data = chatToMap(message);
        db.collection(path).add(data)
                .addOnSuccessListener(ref -> callback.onSuccess(ref.getId()))
                .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    public void getChatHistory(FirestoreListCallback<ChatMessage> callback) {
        String path = userCollection("chat");
        if (path == null) {
            callback.onError("Not authenticated");
            return;
        }
        db.collection(path).orderBy("timestamp").get()
                .addOnSuccessListener(snapshots -> {
                    List<ChatMessage> list = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : snapshots) {
                        list.add(mapToChat(doc));
                    }
                    callback.onSuccess(list);
                })
                .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    // --- Study Session (for analytics) ---

    public void saveStudySession(String date, float hours, FirestoreCallback<Void> callback) {
        String path = userCollection("study_sessions");
        if (path == null) {
            callback.onError("Not authenticated");
            return;
        }
        Map<String, Object> data = new HashMap<>();
        data.put("date", date);
        data.put("hours", hours);
        data.put("timestamp", System.currentTimeMillis());
        db.collection(path).add(data)
                .addOnSuccessListener(ref -> callback.onSuccess(null))
                .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    public void getStudySessions(FirestoreListCallback<Map<String, Object>> callback) {
        String path = userCollection("study_sessions");
        if (path == null) {
            callback.onError("Not authenticated");
            return;
        }
        db.collection(path).get()
                .addOnSuccessListener(snapshots -> {
                    List<Map<String, Object>> list = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : snapshots) {
                        list.add(doc.getData());
                    }
                    callback.onSuccess(list);
                })
                .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    // --- Mapping helpers ---

    private Map<String, Object> subjectToMap(Subject s) {
        Map<String, Object> map = new HashMap<>();
        map.put("name", s.getName());
        map.put("examDate", s.getExamDate());
        map.put("totalTopics", s.getTotalTopics());
        map.put("difficulty", s.getDifficulty());
        map.put("completedTopics", s.getCompletedTopics());
        return map;
    }

    private Subject mapToSubject(DocumentSnapshot doc) {
        Subject s = new Subject();
        s.setId(doc.getId());
        s.setName(doc.getString("name"));
        s.setExamDate(doc.getString("examDate"));
        Long total = doc.getLong("totalTopics");
        s.setTotalTopics(total != null ? total.intValue() : 0);
        s.setDifficulty(doc.getString("difficulty"));
        Long completed = doc.getLong("completedTopics");
        s.setCompletedTopics(completed != null ? completed.intValue() : 0);
        return s;
    }

    private Map<String, Object> taskToMap(Task t) {
        Map<String, Object> map = new HashMap<>();
        map.put("subjectName", t.getSubjectName());
        map.put("topic", t.getTopic());
        map.put("date", t.getDate());
        map.put("estimatedHours", t.getEstimatedHours());
        map.put("status", t.getStatus());
        return map;
    }

    private Task mapToTask(DocumentSnapshot doc) {
        Task t = new Task();
        t.setId(doc.getId());
        t.setSubjectName(doc.getString("subjectName"));
        t.setTopic(doc.getString("topic"));
        t.setDate(doc.getString("date"));
        Double hours = doc.getDouble("estimatedHours");
        t.setEstimatedHours(hours != null ? hours.floatValue() : 0f);
        t.setStatus(doc.getString("status"));
        return t;
    }

    private Map<String, Object> moodToMap(MoodEntry m) {
        Map<String, Object> map = new HashMap<>();
        map.put("mood", m.getMood());
        map.put("date", m.getDate());
        map.put("timestamp", m.getTimestamp());
        return map;
    }

    private MoodEntry mapToMood(DocumentSnapshot doc) {
        MoodEntry m = new MoodEntry();
        m.setId(doc.getId());
        m.setMood(doc.getString("mood"));
        m.setDate(doc.getString("date"));
        Long ts = doc.getLong("timestamp");
        m.setTimestamp(ts != null ? ts : 0L);
        return m;
    }

    private Map<String, Object> vivaToMap(VivaQuestion v) {
        Map<String, Object> map = new HashMap<>();
        map.put("question", v.getQuestion());
        map.put("hint", v.getHint());
        map.put("subject", v.getSubject());
        map.put("status", v.getStatus());
        return map;
    }

    private VivaQuestion mapToViva(DocumentSnapshot doc) {
        VivaQuestion v = new VivaQuestion();
        v.setId(doc.getId());
        v.setQuestion(doc.getString("question"));
        v.setHint(doc.getString("hint"));
        v.setSubject(doc.getString("subject"));
        v.setStatus(doc.getString("status"));
        return v;
    }

    private Map<String, Object> distractionToMap(DistractionEntry d) {
        Map<String, Object> map = new HashMap<>();
        map.put("appName", d.getAppName());
        map.put("minutes", d.getMinutes());
        map.put("date", d.getDate());
        return map;
    }

    private DistractionEntry mapToDistraction(DocumentSnapshot doc) {
        DistractionEntry d = new DistractionEntry();
        d.setId(doc.getId());
        d.setAppName(doc.getString("appName"));
        Long mins = doc.getLong("minutes");
        d.setMinutes(mins != null ? mins.intValue() : 0);
        d.setDate(doc.getString("date"));
        return d;
    }

    private Map<String, Object> placementToMap(PlacementScore p) {
        Map<String, Object> map = new HashMap<>();
        map.put("subject", p.getSubject());
        map.put("percentage", p.getPercentage());
        map.put("lastUpdated", p.getLastUpdated());
        return map;
    }

    private PlacementScore mapToPlacement(DocumentSnapshot doc) {
        PlacementScore p = new PlacementScore();
        p.setId(doc.getId());
        p.setSubject(doc.getString("subject"));
        Double pct = doc.getDouble("percentage");
        p.setPercentage(pct != null ? pct.floatValue() : 0f);
        Long updated = doc.getLong("lastUpdated");
        p.setLastUpdated(updated != null ? updated : 0L);
        return p;
    }

    private Map<String, Object> chatToMap(ChatMessage c) {
        Map<String, Object> map = new HashMap<>();
        map.put("message", c.getMessage());
        map.put("isUser", c.isUser());
        map.put("timestamp", c.getTimestamp());
        return map;
    }

    private ChatMessage mapToChat(DocumentSnapshot doc) {
        ChatMessage c = new ChatMessage();
        c.setId(doc.getId());
        c.setMessage(doc.getString("message"));
        Boolean isUser = doc.getBoolean("isUser");
        c.setUser(isUser != null && isUser);
        Long ts = doc.getLong("timestamp");
        c.setTimestamp(ts != null ? ts : 0L);
        return c;
    }
}
