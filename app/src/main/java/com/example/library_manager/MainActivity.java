package com.example.library_manager;

import android.graphics.Color;
import android.graphics.Typeface;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

import java.util.Calendar;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private BooksDatabase database;
    private EditText searchInput;
    private EditText titleInput;
    private EditText authorInput;
    private EditText yearInput;
    private CheckBox availableInput;
    private TextView bookCount;
    private LinearLayout booksContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        database = new BooksDatabase(this);
        searchInput = findViewById(R.id.search_input);
        titleInput = findViewById(R.id.title_input);
        authorInput = findViewById(R.id.author_input);
        yearInput = findViewById(R.id.year_input);
        availableInput = findViewById(R.id.available_input);
        bookCount = findViewById(R.id.book_count);
        booksContainer = findViewById(R.id.books_container);

        findViewById(R.id.add_button).setOnClickListener(view -> addBook());
        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                refreshBooks();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
        refreshBooks();
    }

    @Override
    protected void onDestroy() {
        database.close();
        super.onDestroy();
    }

    private void addBook() {
        BookForm form = readForm(titleInput, authorInput, yearInput, availableInput);
        if (form == null) {
            return;
        }
        database.addBook(form.title, form.author, form.year, form.available);
        titleInput.setText("");
        authorInput.setText("");
        yearInput.setText("");
        availableInput.setChecked(true);
        refreshBooks();
    }

    private BookForm readForm(EditText titleField, EditText authorField, EditText yearField,
                              CheckBox availabilityField) {
        String title = titleField.getText().toString().trim();
        String author = authorField.getText().toString().trim();
        String yearText = yearField.getText().toString().trim();

        if (title.isEmpty()) {
            titleField.setError("Enter a title");
            titleField.requestFocus();
            return null;
        }
        if (author.isEmpty()) {
            authorField.setError("Enter an author");
            authorField.requestFocus();
            return null;
        }
        if (yearText.isEmpty()) {
            yearField.setError("Enter a publication year");
            yearField.requestFocus();
            return null;
        }

        int year;
        try {
            year = Integer.parseInt(yearText);
        } catch (NumberFormatException exception) {
            yearField.setError("Enter a valid year");
            yearField.requestFocus();
            return null;
        }
        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
        if (year < 1000 || year > currentYear) {
            yearField.setError("Year must be between 1000 and " + currentYear);
            yearField.requestFocus();
            return null;
        }
        return new BookForm(title, author, year, availabilityField.isChecked());
    }

    private void refreshBooks() {
        if (database == null) {
            return;
        }
        bookCount.setText(database.getBookCount() + " books in your library");
        booksContainer.removeAllViews();
        List<Book> books = database.getBooks(searchInput.getText().toString());
        if (books.isEmpty()) {
            TextView emptyMessage = new TextView(this);
            emptyMessage.setText(searchInput.getText().length() == 0
                    ? "No books yet. Add one above."
                    : "No books match that title.");
            emptyMessage.setTextColor(Color.rgb(101, 113, 138));
            emptyMessage.setTextSize(15);
            emptyMessage.setPadding(4, 18, 4, 18);
            booksContainer.addView(emptyMessage);
            return;
        }
        for (Book book : books) {
            booksContainer.addView(createBookCard(book));
        }
    }

    private View createBookCard(Book book) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(14), dp(16), dp(12));
        card.setBackgroundColor(Color.WHITE);
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardParams.bottomMargin = dp(10);
        card.setLayoutParams(cardParams);
        card.setElevation(dp(2));

        TextView title = new TextView(this);
        title.setText(book.getTitle());
        title.setTextColor(Color.rgb(23, 35, 59));
        title.setTextSize(17);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        card.addView(title);

        TextView details = new TextView(this);
        details.setText(book.getAuthor() + "  ·  " + book.getYearPublished()
                + "  ·  " + (book.isAvailable() ? "Available" : "Checked out"));
        details.setTextColor(book.isAvailable() ? Color.rgb(67, 117, 91) : Color.rgb(155, 91, 62));
        details.setTextSize(14);
        LinearLayout.LayoutParams detailsParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        detailsParams.topMargin = dp(5);
        card.addView(details, detailsParams);

        LinearLayout actions = new LinearLayout(this);
        actions.setGravity(Gravity.END);
        LinearLayout.LayoutParams actionsParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        actionsParams.topMargin = dp(8);
        card.addView(actions, actionsParams);
        MaterialButton editButton = actionButton("Edit", false);
        editButton.setOnClickListener(view -> showEditDialog(book));
        actions.addView(editButton);
        MaterialButton deleteButton = actionButton("Delete", true);
        deleteButton.setOnClickListener(view -> confirmDelete(book));
        LinearLayout.LayoutParams deleteParams = (LinearLayout.LayoutParams) deleteButton.getLayoutParams();
        deleteParams.leftMargin = dp(8);
        deleteButton.setLayoutParams(deleteParams);
        actions.addView(deleteButton);
        return card;
    }

    private MaterialButton actionButton(String text, boolean destructive) {
        MaterialButton button = new MaterialButton(this, null,
                com.google.android.material.R.attr.materialButtonOutlinedStyle);
        button.setText(text);
        button.setAllCaps(false);
        button.setTextSize(13);
        button.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        button.setTextColor(destructive ? Color.rgb(156, 56, 56) : Color.rgb(52, 79, 145));
        button.setBackgroundTintList(ColorStateList.valueOf(
                destructive ? Color.rgb(255, 241, 239) : Color.WHITE));
        button.setStrokeColor(ColorStateList.valueOf(
                destructive ? Color.rgb(246, 213, 209) : Color.rgb(214, 223, 244)));
        button.setStrokeWidth(dp(1));
        button.setCornerRadius(dp(10));
        button.setInsetTop(0);
        button.setInsetBottom(0);
        button.setMinHeight(0);
        button.setMinimumHeight(0);
        button.setMinWidth(0);
        button.setMinimumWidth(0);
        button.setPadding(dp(14), 0, dp(14), 0);
        button.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(38)));
        return button;
    }

    private void showEditDialog(Book book) {
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(24), dp(8), dp(24), 0);

        EditText title = dialogInput("Title", book.getTitle(), false);
        EditText author = dialogInput("Author", book.getAuthor(), false);
        EditText year = dialogInput("Publication year", String.valueOf(book.getYearPublished()), true);
        CheckBox available = new CheckBox(this);
        available.setText("Available to borrow");
        available.setChecked(book.isAvailable());
        form.addView(title);
        form.addView(author);
        form.addView(year);
        form.addView(available);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Edit book")
                .setView(form)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", null)
                .create();
        dialog.setOnShowListener(ignored -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(view -> {
                    BookForm updated = readForm(title, author, year, available);
                    if (updated != null) {
                        database.updateBook(book.getId(), updated.title, updated.author,
                                updated.year, updated.available);
                        dialog.dismiss();
                        refreshBooks();
                    }
                }));
        dialog.show();
    }

    private EditText dialogInput(String hint, String value, boolean numeric) {
        EditText input = new EditText(this);
        input.setHint(hint);
        input.setSingleLine(true);
        input.setText(value);
        input.setInputType(numeric ? android.text.InputType.TYPE_CLASS_NUMBER
                : android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        return input;
    }

    private void confirmDelete(Book book) {
        new AlertDialog.Builder(this)
                .setTitle("Delete book?")
                .setMessage("Remove \"" + book.getTitle() + "\" from your library?")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (dialog, which) -> {
                    database.deleteBook(book.getId());
                    refreshBooks();
                })
                .show();
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private static class BookForm {
        final String title;
        final String author;
        final int year;
        final boolean available;

        BookForm(String title, String author, int year, boolean available) {
            this.title = title;
            this.author = author;
            this.year = year;
            this.available = available;
        }
    }
}