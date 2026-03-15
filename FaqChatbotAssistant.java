import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Main application class for the FAQ Chatbot Assistant.
 * This class serves as the entry point of the application.
 */
public class FaqChatbotAssistant {

    public static void main(String[] args) {
        // Run GUI construction on the Event Dispatch Thread for thread safety
        SwingUtilities.invokeLater(() -> {
            ChatbotEngine engine = new ChatbotEngine();
            new ChatbotUI(engine);
        });
    }
}

/**
 * Handles the logic of storing FAQ data and matching user questions to answers.
 * Provides modular separation of logic from the user interface.
 */
class ChatbotEngine {
    private final Map<String, String> faqDatabase;

    public ChatbotEngine() {
        faqDatabase = new HashMap<>();
        initializeFaqData();
    }

    /**
     * Populates the predefined FAQ database using a HashMap.
     */
    private void initializeFaqData() {
        faqDatabase.put("What courses are offered?",
                "We offer a variety of undergraduate and postgraduate courses in Engineering, Arts, Science, and Commerce.");
        faqDatabase.put("What is the admission process?",
                "The admission process includes submitting an online application, followed by an entrance exam and a personal interview.");
        faqDatabase.put("What are the course fees?",
                "Course fees vary depending on the program. On average, undergraduate programs cost $10,000 per year.");
        faqDatabase.put("Is hostel facility available?",
                "Yes, we provide separate hostel facilities for boys and girls with all necessary amenities.");
        faqDatabase.put("What are the college timings?",
                "The college is open from 9:00 AM to 5:00 PM, Monday through Friday.");
        faqDatabase.put("How can I contact the college?",
                "You can contact us via email at contact@college.edu or call the administration office at +1-234-567-8900.");
    }

    /**
     * Processes the user query and attempts to find the best match using simple
     * keyword matching.
     * 
     * @param query The user's input question
     * @return The corresponding answer, or a default message if no match is found
     */
    public String getAnswer(String query) {
        if (query == null || query.trim().isEmpty()) {
            return "Please enter a valid question.";
        }

        // Normalize the query: lowercase and remove non-alphanumeric characters
        // (excluding spaces)
        String normalizedQuery = query.toLowerCase().replaceAll("[^a-z0-9\\s]", "");
        String[] queryWords = normalizedQuery.split("\\s+");

        String bestAnswer = null;
        int maxScore = 0;

        // Iterate through all stored FAQs to find the best matching question
        for (Map.Entry<String, String> entry : faqDatabase.entrySet()) {
            String normalizedQuestion = entry.getKey().toLowerCase().replaceAll("[^a-z0-9\\s]", "");
            String[] questionWords = normalizedQuestion.split("\\s+");

            int score = calculateMatchScore(queryWords, questionWords);

            // Keep track of the question with the highest keyword match score
            if (score > maxScore) {
                maxScore = score;
                bestAnswer = entry.getValue();
            }
        }

        // We require at least one meaningful keyword match to return an answer
        if (maxScore > 0 && bestAnswer != null) {
            return bestAnswer;
        }

        return "Sorry, I don't have an answer for that question.";
    }

    /**
     * Calculates a simple match score between query words and question words.
     */
    private int calculateMatchScore(String[] queryWords, String[] questionWords) {
        int score = 0;
        for (String qWord : queryWords) {
            // Ignore very short words (rudimentary stop word filtering)
            if (qWord.length() <= 2) {
                continue;
            }

            for (String faqWord : questionWords) {
                if (qWord.equals(faqWord)) {
                    score++;
                    break; // Word matched, move to the next query word
                }
            }
        }
        return score;
    }
}

/**
 * Handles the Graphical User Interface for the chatbot using Java Swing.
 */
class ChatbotUI {
    private final ChatbotEngine engine;

    // UI Components
    private JFrame frame;
    private JTextArea chatArea;
    private JTextField inputField;
    private JButton sendButton;
    private JButton clearButton;
    private JButton exitButton;

    public ChatbotUI(ChatbotEngine engine) {
        this.engine = engine;
        initializeGUI();
    }

    /**
     * Sets up the Swing components and layouts.
     */
    private void initializeGUI() {
        frame = new JFrame("FAQ Chatbot Assistant");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(500, 600);
        frame.setLocationRelativeTo(null); // Center the window on screen
        frame.setLayout(new BorderLayout(10, 10));

        // Create the chat display area (read-only)
        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setLineWrap(true);
        chatArea.setWrapStyleWord(true);
        chatArea.setFont(new Font("SansSerif", Font.PLAIN, 14));
        chatArea.setMargin(new Insets(10, 10, 10, 10));

        // Add scroll pane for chat history
        JScrollPane scrollPane = new JScrollPane(chatArea);
        frame.add(scrollPane, BorderLayout.CENTER);

        // Display welcome message
        appendMessage("Chatbot", "Hello! I am your FAQ Assistant. How can I help you today?\n" +
                "(Try asking about courses, admissions, fees, timings, hostel, or contact info.)");

        // Create the bottom input panel with text field and send button
        JPanel inputPanel = new JPanel(new BorderLayout(5, 5));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));

        inputField = new JTextField();
        inputField.setFont(new Font("SansSerif", Font.PLAIN, 14));

        sendButton = new JButton("Send");

        inputPanel.add(inputField, BorderLayout.CENTER);
        inputPanel.add(sendButton, BorderLayout.EAST);

        // Create the top button panel for Clear and Exit options
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        clearButton = new JButton("Clear Chat");
        exitButton = new JButton("Exit");

        topPanel.add(clearButton);
        topPanel.add(exitButton);

        frame.add(topPanel, BorderLayout.NORTH);
        frame.add(inputPanel, BorderLayout.SOUTH);

        // Attach action listeners to buttons
        setupListeners();

        // Display the window and focus the input field
        frame.setVisible(true);
        inputField.requestFocusInWindow();
    }

    /**
     * Sets up action listeners for buttons and the input field.
     */
    private void setupListeners() {
        // Send button clicks
        sendButton.addActionListener(e -> processUserInput());

        // Pressing Enter key in the text field
        inputField.addActionListener(e -> processUserInput());

        // Clear chat button clicks
        clearButton.addActionListener(e -> {
            chatArea.setText("");
            appendMessage("Chatbot", "Chat cleared. How can I help you?");
            inputField.requestFocusInWindow();
        });

        // Exit button clicks
        exitButton.addActionListener(e -> {
            frame.dispose(); // Close window gracefully
            System.exit(0);
        });
    }

    /**
     * Processes the text entered by the user, updates the UI, and fetches the
     * answer.
     */
    private void processUserInput() {
        String userInput = inputField.getText().trim();

        if (!userInput.isEmpty()) {
            // Display user message in chat
            appendMessage("You", userInput);

            // Clear input field for next message
            inputField.setText("");

            // Process the input using the engine to get an answer
            String response = engine.getAnswer(userInput);

            // Display chatbot response
            appendMessage("Chatbot", response);
        }

        // Return focus to input field
        inputField.requestFocusInWindow();
    }

    /**
     * Helper method to append a formatted message to the chat area.
     * 
     * @param sender  The name of the sender ("You" or "Chatbot")
     * @param message The message text
     */
    private void appendMessage(String sender, String message) {
        chatArea.append("[" + sender + "]: " + message + "\n\n");
        // Auto-scroll to the bottom of the chat dynamically
        chatArea.setCaretPosition(chatArea.getDocument().getLength());
    }
}
