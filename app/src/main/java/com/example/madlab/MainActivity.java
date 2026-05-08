package com.example.madlab;

import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.animation.ValueAnimator;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.card.MaterialCardView;

import com.example.madlab.db.AppDatabase;
import com.example.madlab.db.NoteEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Executor;

public class MainActivity extends AppCompatActivity {

    private FrameLayout notesContainer;
    private final Random random = new Random();
    private final List<NoteViewWrapper> noteWrappers = new ArrayList<>();
    private String currentFilter = "All";
    private boolean isDialogActive = false;
    private AppDatabase database;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private enum NoteType {
        JOURNAL("Journal", "📔", R.color.note_journal),
        IDEA("Idea", "💡", R.color.note_idea),
        SECRET("Secret", "🔒", R.color.note_secret),
        STAR("Star", "⭐", R.color.cyberpunk_purple);

        final String label;
        final String icon;
        final int colorRes;

        NoteType(String label, String icon, int colorRes) {
            this.label = label;
            this.icon = icon;
            this.colorRes = colorRes;
        }
    }

    private static class NoteViewWrapper {
        View view;
        NoteType type;
        String content;
        ObjectAnimator animator;
        int dbId; // Store DB ID for updates

        NoteViewWrapper(View view, NoteType type, String content, ObjectAnimator animator, int dbId) {
            this.view = view;
            this.type = type;
            this.content = content;
            this.animator = animator;
            this.dbId = dbId;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        
        notesContainer = findViewById(R.id.notes_container);
        database = AppDatabase.getDatabase(this);
        addStars(120);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        setupButtons();
        setupFilters();

        notesContainer.post(this::loadNotesFromDatabase);
    }

    private void loadNotesFromDatabase() {
        executor.execute(() -> {
            List<NoteEntity> notes = database.noteDao().getAllNotes();
            runOnUiThread(() -> {
                if (notes.isEmpty()) {
                    addSampleNotes(10);
                } else {
                    for (NoteEntity note : notes) {
                        addNoteToUI(note);
                    }
                }
            });
        });
    }

    private void setupButtons() {
        findViewById(R.id.btn_new_note).setOnClickListener(v -> showNoteDialog(null));
        findViewById(R.id.btn_plus_5).setOnClickListener(v -> addSampleNotes(5));
        findViewById(R.id.btn_clear_all).setOnClickListener(v -> clearAllNotes());
    }

    private void setupFilters() {
        findViewById(R.id.filter_all).setOnClickListener(v -> applyFilter("All"));
        findViewById(R.id.filter_journal).setOnClickListener(v -> applyFilter("Journal"));
        findViewById(R.id.filter_idea).setOnClickListener(v -> applyFilter("Idea"));
        findViewById(R.id.filter_secret).setOnClickListener(v -> applyFilter("Secret"));
        findViewById(R.id.filter_star).setOnClickListener(v -> applyFilter("Star"));
        
        // Initial UI state
        updateFilterUI("All");
    }

    private void applyFilter(String filter) {
        currentFilter = filter;
        for (NoteViewWrapper wrapper : noteWrappers) {
            if (filter.equals("All") || wrapper.type.label.equals(filter)) {
                wrapper.view.setVisibility(View.VISIBLE);
            } else {
                wrapper.view.setVisibility(View.GONE);
            }
        }

        // Update UI of filter buttons
        updateFilterUI(filter);
        Toast.makeText(this, "Filter: " + filter, Toast.LENGTH_SHORT).show();
    }

    private void updateFilterUI(String selectedFilter) {
        int[] filterIds = {R.id.filter_all, R.id.filter_journal, R.id.filter_idea, R.id.filter_secret, R.id.filter_star};
        String[] labels = {"All", "Journal", "Idea", "Secret", "Star"};

        for (int k = 0; k < filterIds.length; k++) {
            View view = findViewById(filterIds[k]);
            if (labels[k].equals(selectedFilter)) {
                view.setBackgroundResource(R.drawable.bg_cyberpunk_selected);
            } else {
                view.setBackground(null);
            }
        }
    }

    private void addStars(int count) {
        notesContainer.post(() -> {
            int[] neonColors = {Color.WHITE, Color.parseColor("#BC00FF"), Color.parseColor("#00F2FF")};
            for (int i = 0; i < count; i++) {
                View star = new View(this);
                int size = random.nextInt(3) + 2;
                FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(size, size);
                params.leftMargin = random.nextInt(notesContainer.getWidth());
                params.topMargin = random.nextInt(notesContainer.getHeight());
                star.setLayoutParams(params);
                star.setBackgroundColor(neonColors[random.nextInt(neonColors.length)]);
                star.setAlpha(random.nextFloat() * 0.7f + 0.1f);
                notesContainer.addView(star, 0);

                ObjectAnimator animator = ObjectAnimator.ofFloat(star, View.ALPHA, star.getAlpha(), 0.1f);
                animator.setDuration(1500 + random.nextInt(2500));
                animator.setRepeatMode(ValueAnimator.REVERSE);
                animator.setRepeatCount(ValueAnimator.INFINITE);
                animator.start();
            }
        });
    }

    private void addSampleNotes(int count) {
        String[] contents = {
            "Exploring the galaxy of thoughts.", "Don't forget to recharge.", 
            "Cosmic UI is the future.", "Stay creative in space.",
            "Meeting at the nebula.", "Drafting interstellar plans.",
            "Reflecting on starlight.", "Gravity is just a suggestion."
        };
        notesContainer.post(() -> {
            for (int i = 0; i < count; i++) {
                NoteType type = NoteType.values()[random.nextInt(NoteType.values().length)];
                int x = random.nextInt(Math.max(1, notesContainer.getWidth() - 400));
                int y = random.nextInt(Math.max(1, notesContainer.getHeight() - 200));
                float rotation = (random.nextFloat() - 0.5f) * 20f;
                createNewNote(type, contents[random.nextInt(contents.length)], x, y, rotation);
            }
        });
    }

    private void addNoteToUI(NoteEntity entity) {
        NoteType type = NoteType.valueOf(entity.type);
        View noteView = LayoutInflater.from(this).inflate(R.layout.item_note, notesContainer, false);
        updateNoteView(noteView, type, entity.content);

        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
        );
        params.leftMargin = entity.x;
        params.topMargin = entity.y;
        params.rightMargin = -2000; 
        params.bottomMargin = -2000;

        noteView.setLayoutParams(params);
        noteView.setRotation(entity.rotation);

        notesContainer.addView(noteView);

        ObjectAnimator floatingAnimator = startFloatingAnimation(noteView);
        NoteViewWrapper wrapper = new NoteViewWrapper(noteView, type, entity.content, floatingAnimator, entity.id);
        noteWrappers.add(wrapper);
        
        setupNoteInteractions(wrapper);
        
        if (!currentFilter.equals("All") && !type.label.equals(currentFilter)) {
            noteView.setVisibility(View.GONE);
        }
    }

    private void createNewNote(NoteType type, String content, int x, int y, float rotation) {
        NoteEntity entity = new NoteEntity(type.name(), content, x, y, rotation);
        executor.execute(() -> {
            long id = database.noteDao().insert(entity);
            entity.id = (int) id;
            runOnUiThread(() -> addNoteToUI(entity));
        });
    }

    private void updateNoteInDatabase(NoteViewWrapper wrapper) {
        // Capture exact layout parameters to ensure we save the 'resting' position
        FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) wrapper.view.getLayoutParams();
        final int x = params.leftMargin;
        final int y = params.topMargin;
        final float rotation = wrapper.view.getRotation();
        final String content = wrapper.content;
        final String typeName = wrapper.type.name();
        final int id = wrapper.dbId;

        executor.execute(() -> {
            NoteEntity entity = new NoteEntity(typeName, content, x, y, rotation);
            entity.id = id;
            database.noteDao().update(entity);
        });
    }

    private void deleteNoteFromDatabase(NoteViewWrapper wrapper) {
        executor.execute(() -> {
            NoteEntity entity = new NoteEntity();
            entity.id = wrapper.dbId;
            database.noteDao().delete(entity);
        });
    }

    private void updateNoteView(View view, NoteType type, String content) {
        TextView titleTv = view.findViewById(R.id.note_title);
        TextView contentTv = view.findViewById(R.id.note_content);
        TextView iconTv = view.findViewById(R.id.note_icon);
        View colorStrip = view.findViewById(R.id.note_color_strip);
        
        titleTv.setText(type.label);
        iconTv.setText(type.icon);
        
        if (type == NoteType.SECRET) {
            contentTv.setText("••••••••••••••••");
            contentTv.setAlpha(0.6f);
        } else {
            contentTv.setText(content);
            contentTv.setAlpha(1.0f);
        }
        
        int color = getResources().getColor(type.colorRes, getTheme());
        colorStrip.setBackgroundColor(color);

        // Set initial shadow color (subtle glow)
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
            view.setOutlineSpotShadowColor(color);
            view.setOutlineAmbientShadowColor(color);
        }
    }

    private void setupNoteInteractions(NoteViewWrapper wrapper) {
        View view = wrapper.view;
        final float[] dX = new float[1];
        final float[] dY = new float[1];
        final float[] startX = new float[1];
        final float[] startY = new float[1];
        final long[] lastTouchTime = new long[1];
        final boolean[] isDragging = {false};

        // Hover support for mouse/pointer
        view.setOnHoverListener((v, event) -> {
            switch (event.getAction()) {
                case MotionEvent.ACTION_HOVER_ENTER:
                    applyGlow(v, true);
                    break;
                case MotionEvent.ACTION_HOVER_EXIT:
                    if (!isDragging[0]) applyGlow(v, false);
                    break;
            }
            return false;
        });

        view.setOnTouchListener((v, event) -> {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    wrapper.animator.cancel();
                    dX[0] = v.getX() - event.getRawX();
                    dY[0] = v.getY() - event.getRawY();
                    startX[0] = event.getRawX();
                    startY[0] = event.getRawY();
                    v.animate().scaleX(1.15f).scaleY(1.15f).rotation(0).setDuration(150).start();
                    applyGlow(v, true);
                    v.bringToFront();
                    lastTouchTime[0] = System.currentTimeMillis();
                    isDragging[0] = false;
                    break;

                case MotionEvent.ACTION_MOVE:
                    float newX = event.getRawX() + dX[0];
                    float newY = event.getRawY() + dY[0];
                    
                    // Horizontal: Allow 80% off-screen
                    float horizontalThreshold = v.getWidth() * 0.8f;
                    // Vertical Bottom: Allow 80% off-screen
                    float verticalThreshold = v.getHeight() * 0.8f;
                    
                    newX = Math.max(-horizontalThreshold, Math.min(newX, notesContainer.getWidth() - (v.getWidth() - horizontalThreshold)));
                    // Vertical Top: Restrict to 0 so it never enters the header area
                    newY = Math.max(0, Math.min(newY, notesContainer.getHeight() - (v.getHeight() - verticalThreshold)));
                    
                    v.setX(newX);
                    v.setY(newY);

                    if (Math.abs(event.getRawX() - startX[0]) > 10 ||
                        Math.abs(event.getRawY() - startY[0]) > 10) {
                        isDragging[0] = true;
                    }
                    break;

                case MotionEvent.ACTION_UP:
                    v.animate().scaleX(1.0f).scaleY(1.0f).setDuration(150).start();
                    v.setAlpha(1.0f);
                    applyGlow(v, false);
                    
                    // 1. Capture the resting position BEFORE resetting translations and starting new animation
                    int restX = (int) v.getX();
                    int restY = (int) v.getY();

                    // 2. Update LayoutParams to store the position permanently
                    FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) v.getLayoutParams();
                    params.leftMargin = restX;
                    params.topMargin = restY;
                    params.rightMargin = -v.getWidth(); 
                    params.bottomMargin = -v.getHeight();

                    v.setTranslationX(0);
                    v.setTranslationY(0);
                    v.setLayoutParams(params);

                    // 3. Update Database with the precise rest position
                    updateNoteInDatabase(wrapper);

                    // 4. Resume floating animation from the new rest position
                    wrapper.animator = startFloatingAnimation(v);

                    if (System.currentTimeMillis() - lastTouchTime[0] < 200 && !isDragging[0]) {
                        v.performClick();
                    }
                    break;
            }
            return true;
        });

        view.setOnClickListener(v -> {
            if (wrapper.type == NoteType.SECRET) {
                authenticateSecret(wrapper);
            } else {
                showNoteDialog(wrapper);
            }
        });
    }

    private void authenticateSecret(NoteViewWrapper wrapper) {
        if (isDialogActive) return;
        isDialogActive = true;

        Executor executor = ContextCompat.getMainExecutor(this);
        BiometricPrompt biometricPrompt = new BiometricPrompt(MainActivity.this,
                executor, new BiometricPrompt.AuthenticationCallback() {
            @Override
            public void onAuthenticationError(int errorCode, @NonNull CharSequence errString) {
                super.onAuthenticationError(errorCode, errString);
                isDialogActive = false;
                Toast.makeText(getApplicationContext(), "Authentication error: " + errString, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onAuthenticationSucceeded(@NonNull BiometricPrompt.AuthenticationResult result) {
                super.onAuthenticationSucceeded(result);
                isDialogActive = false;
                showNoteDialog(wrapper);
            }

            @Override
            public void onAuthenticationFailed() {
                super.onAuthenticationFailed();
                // We don't reset isDialogActive here because the prompt is still visible/active
                Toast.makeText(getApplicationContext(), "Authentication failed", Toast.LENGTH_SHORT).show();
            }
        });

        BiometricPrompt.PromptInfo promptInfo = new BiometricPrompt.PromptInfo.Builder()
                .setTitle("Cosmic Security")
                .setSubtitle("Authenticate to view this Secret Note")
                .setNegativeButtonText("Cancel")
                .build();

        biometricPrompt.authenticate(promptInfo);
    }

    private void applyGlow(View v, boolean active) {
        float elevation = active ? 64f : 4f;
        v.animate().z(elevation).setDuration(250).start();
        
        if (v instanceof com.google.android.material.card.MaterialCardView) {
            com.google.android.material.card.MaterialCardView card = (com.google.android.material.card.MaterialCardView) v;
            View colorStrip = v.findViewById(R.id.note_color_strip);
            int noteColor = Color.WHITE;
            if (colorStrip != null && colorStrip.getBackground() instanceof ColorDrawable) {
                noteColor = ((ColorDrawable) colorStrip.getBackground()).getColor();
            }

            // High-contrast neon stroke when active
            int strokeColor = active ? noteColor : Color.parseColor("#59A855F7");
            int strokeWidth = Math.round((active ? 3f : 1.5f) * getResources().getDisplayMetrics().density);
            
            card.setStrokeColor(strokeColor);
            card.setStrokeWidth(strokeWidth);
            
            // Set medium transparency while dragging
            v.setAlpha(active ? 0.85f : 1.0f);

            // Dynamic Intense Outer Glow (Ambient shadow)
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
                // We use the note color for both shadows to maximize the halo effect
                // Using a more solid shadow for active state to create that "bloom"
                int shadowColor = active ? noteColor : Color.argb(32, 0, 0, 0);
                card.setOutlineSpotShadowColor(shadowColor);
                card.setOutlineAmbientShadowColor(shadowColor);
            }
        }
    }

    private ObjectAnimator startFloatingAnimation(View view) {
        float translationX = (random.nextFloat() - 0.5f) * 30f;
        float translationY = (random.nextFloat() - 0.5f) * 30f;
        float rotation = (random.nextFloat() - 0.5f) * 4f;

        PropertyValuesHolder pvhX = PropertyValuesHolder.ofFloat(View.TRANSLATION_X, view.getTranslationX(), view.getTranslationX() + translationX);
        PropertyValuesHolder pvhY = PropertyValuesHolder.ofFloat(View.TRANSLATION_Y, view.getTranslationY(), view.getTranslationY() + translationY);
        PropertyValuesHolder pvhR = PropertyValuesHolder.ofFloat(View.ROTATION, view.getRotation(), view.getRotation() + rotation);

        ObjectAnimator animator = ObjectAnimator.ofPropertyValuesHolder(view, pvhX, pvhY, pvhR);
        animator.setDuration(4000 + random.nextInt(2000));
        animator.setRepeatMode(ValueAnimator.REVERSE);
        animator.setRepeatCount(ValueAnimator.INFINITE);
        animator.setInterpolator(new AccelerateDecelerateInterpolator());
        animator.start();
        return animator;
    }

    private void showNoteDialog(NoteViewWrapper editingWrapper) {
        if (isDialogActive) return;
        isDialogActive = true;

        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_new_note, null);
        TextView titleTv = dialogView.findViewById(R.id.dialog_title);
        EditText input = dialogView.findViewById(R.id.note_input);
        View catSelector = dialogView.findViewById(R.id.category_selector);
        TextView catIcon = dialogView.findViewById(R.id.selected_category_icon);
        TextView catName = dialogView.findViewById(R.id.selected_category_name);
        TextView btnPin = dialogView.findViewById(R.id.btn_pin);
        TextView btnCancel = dialogView.findViewById(R.id.btn_cancel);
        TextView btnDelete = dialogView.findViewById(R.id.btn_delete);

        final NoteType[] selectedType = {NoteType.JOURNAL};

        if (editingWrapper != null) {
            titleTv.setText("Edit Cosmic Note");
            input.setText(editingWrapper.content);
            selectedType[0] = editingWrapper.type;
            catIcon.setText(selectedType[0].icon);
            catName.setText(selectedType[0].label);
            btnPin.setText("Update Note");
            btnDelete.setVisibility(View.VISIBLE);
        }

        final AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .create();

        dialog.setOnDismissListener(d -> isDialogActive = false);

        btnDelete.setOnClickListener(v -> {
            if (editingWrapper == null) return;
            new AlertDialog.Builder(this)
                .setTitle("Delete Note?")
                .setMessage("This note will be lost in space.")
                .setPositiveButton("Delete", (d, which) -> {
                    notesContainer.removeView(editingWrapper.view);
                    noteWrappers.remove(editingWrapper);
                    deleteNoteFromDatabase(editingWrapper);
                })
                .setNegativeButton("Cancel", null)
                .show();
            dialog.dismiss();
        });

        catSelector.setOnClickListener(v -> {
            final NoteType[] types = NoteType.values();
            String[] names = new String[types.length];
            for(int i=0; i<types.length; i++) names[i] = types[i].icon + " " + types[i].label;

            new AlertDialog.Builder(this)
                .setItems(names, (d, which) -> {
                    selectedType[0] = types[which];
                    catIcon.setText(selectedType[0].icon);
                    catName.setText(selectedType[0].label);
                }).show();
        });
        
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnPin.setOnClickListener(v -> {
            String content = input.getText().toString();
            if (content.isEmpty()) return;

            if (editingWrapper != null) {
                editingWrapper.type = selectedType[0];
                editingWrapper.content = content;
                updateNoteView(editingWrapper.view, editingWrapper.type, editingWrapper.content);
                updateNoteInDatabase(editingWrapper);
            } else {
                createNewNote(selectedType[0], content, 100 + random.nextInt(300), 200 + random.nextInt(400), 0);
            }
            dialog.dismiss();
        });

        dialog.show();
    }

    private void clearAllNotes() {
        if (isDialogActive) return;
        isDialogActive = true;

        AlertDialog dialog = new AlertDialog.Builder(this)
            .setTitle("Clear All?")
            .setMessage("This will delete all notes in the cosmos.")
            .setPositiveButton("Yes", (d, which) -> {
                for (NoteViewWrapper wrapper : noteWrappers) {
                    notesContainer.removeView(wrapper.view);
                }
                noteWrappers.clear();
                executor.execute(() -> database.noteDao().deleteAll());
            })
            .setNegativeButton("No", null)
            .create();

        dialog.setOnDismissListener(d -> isDialogActive = false);
        dialog.show();
    }
}