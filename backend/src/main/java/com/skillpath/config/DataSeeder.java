package com.skillpath.config;

import com.skillpath.entity.*;
import com.skillpath.entity.Question.DifficultyLevel;
import com.skillpath.repository.LearningPathRepository;
import com.skillpath.repository.QuestionRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * Seeds initial career learning roadmaps and MCQ question bank into MySQL
 * when the database tables are empty. Safe and idempotent on restarts.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final LearningPathRepository learningPathRepository;
    private final QuestionRepository questionRepository;

    public DataSeeder(LearningPathRepository learningPathRepository, QuestionRepository questionRepository) {
        this.learningPathRepository = learningPathRepository;
        this.questionRepository = questionRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (learningPathRepository.count() == 0) {
            seedLearningPaths();
        }
        if (questionRepository.count() == 0) {
            seedQuestions();
        }
    }

    private void seedLearningPaths() {
        // 1. Java Full Stack Developer
        LearningPath javaPath = createPath(
                "java-full-stack",
                "Java Full Stack Developer",
                "Master Core Java, MySQL, Spring Boot REST APIs, Spring Security with JWT, and React.js to build production full-stack applications.",
                "BEGINNER_TO_ADVANCED",
                16
        );
        LearningStage j1 = addStage(javaPath, 1, "Core Java & OOP", "Build a rock-solid foundation in Java syntax and object-oriented design.", 20);
        LearningTopic j1t1 = addTopic(j1, 1, "Java Syntax & Control Flow", "Variables, data types, loops, conditionals, and methods.", 4, "Practice loops, arrays, and method decomposition.");
        LearningTopic j1t2 = addTopic(j1, 2, "Object-Oriented Programming (OOP)", "Classes, objects, inheritance, polymorphism, encapsulation, and abstraction.", 6, "Design class hierarchies with interfaces and abstract classes.", j1t1);
        LearningTopic j1t3 = addTopic(j1, 3, "Collections & Generics", "List, Set, Map, Queue, iterators, and type-safe generics.", 5, "Implement frequency counters and sorting with Comparator.", j1t2);
        LearningTopic j1t4 = addTopic(j1, 4, "Exception Handling & Streams", "Checked vs unchecked exceptions, try-with-resources, lambdas, and Stream API.", 5, "Refactor loops into clean filter/map/collect pipelines.", j1t3);

        LearningStage j2 = addStage(javaPath, 2, "Database & JDBC", "Learn relational modeling, SQL queries, and connecting Java to MySQL.", 14);
        LearningTopic j2t1 = addTopic(j2, 1, "MySQL & Relational Design", "Primary/foreign keys, normalization, joins, indexes, and aggregations.", 7, "Design a normalized schema in MySQL Workbench.", j1t1);
        LearningTopic j2t2 = addTopic(j2, 2, "JDBC & Connection Management", "PreparedStatement, ResultSet, transactions, and DAO pattern.", 7, "Build a CRUD DAO without SQL injection.", j1t4, j2t1);

        LearningStage j3 = addStage(javaPath, 3, "Spring Boot & REST APIs", "Build layered backend services with Spring Web, JPA, and Security.", 24);
        LearningTopic j3t1 = addTopic(j3, 1, "Spring Boot & Dependency Injection", "IoC container, beans, profiles, and layered architecture.", 6, "Structure controller, service, and repository packages.", j2t2);
        LearningTopic j3t2 = addTopic(j3, 2, "Spring Data JPA & Hibernate", "Entities, relationships, derived queries, and DTO mapping.", 8, "Map OneToMany and ManyToOne entities cleanly.", j3t1);
        LearningTopic j3t3 = addTopic(j3, 3, "REST APIs & Bean Validation", "HTTP verbs, status codes, @Valid, and @RestControllerAdvice.", 5, "Return standardized API error responses.", j3t2);
        LearningTopic j3t4 = addTopic(j3, 4, "Spring Security & JWT", "BCrypt hashing, stateless sessions, JWT filters, and ownership checks.", 5, "Protect endpoints and derive user from SecurityContext.", j3t3);

        LearningStage j4 = addStage(javaPath, 4, "React Frontend & Integration", "Build responsive SaaS dashboards and connect them to Spring Boot.", 18);
        LearningTopic j4t1 = addTopic(j4, 1, "Modern JavaScript (ES6+)", "Promises, async/await, destructuring, modules, and array methods.", 6, "Master async API calls and immutable state updates.");
        LearningTopic j4t2 = addTopic(j4, 2, "React Components, Hooks & Router", "useState, useEffect, Context API, protected routes, and forms.", 7, "Build reusable UI components and auth context.", j4t1);
        LearningTopic j4t3 = addTopic(j4, 3, "Axios Integration & Deployment", "Axios interceptors, CORS, env variables, and production builds.", 5, "Attach Bearer tokens automatically on every request.", j3t4, j4t2);

        // 2. Python Developer
        LearningPath pyPath = createPath(
                "python-developer",
                "Python Developer",
                "Become job-ready in Python programming, data structures, backend APIs, testing, and automation.",
                "BEGINNER_TO_INTERMEDIATE",
                12
        );
        LearningStage p1 = addStage(pyPath, 1, "Python Core", "Core syntax, data structures, and clean Pythonic code.", 18);
        LearningTopic p1t1 = addTopic(p1, 1, "Variables, Types & Control Flow", "Strings, numbers, conditionals, and loops.", 5, "Solve 20 basic control-flow exercises.");
        LearningTopic p1t2 = addTopic(p1, 2, "Functions, Modules & Virtualenvs", "Arguments, *args/**kwargs, scope, pip, and venv.", 6, "Organize reusable modules in virtual environments.", p1t1);
        LearningTopic p1t3 = addTopic(p1, 3, "Python OOP & File Handling", "Classes, dunder methods, inheritance, JSON/CSV, and exceptions.", 7, "Build a CLI expense tracker using OOP.", p1t2);

        LearningStage p2 = addStage(pyPath, 2, "Backend APIs & Databases", "Build REST APIs with FastAPI/Flask and connect to SQL databases.", 16);
        LearningTopic p2t1 = addTopic(p2, 1, "SQL & ORM Basics", "Relational queries, SQLAlchemy models, and migrations.", 8, "Model users and tasks in SQL.", p1t3);
        LearningTopic p2t2 = addTopic(p2, 2, "REST APIs & Pytest", "Routing, Pydantic validation, status codes, and unit testing.", 8, "Write pytest suites for API endpoints.", p2t1);

        // 3. Machine Learning Engineer
        LearningPath mlPath = createPath(
                "machine-learning-engineer",
                "Machine Learning Engineer",
                "Structured path from Python fundamentals and math to classical ML, deep learning, and Generative AI.",
                "BEGINNER_TO_ADVANCED",
                20
        );
        LearningStage m1 = addStage(mlPath, 1, "Python Fundamentals", "Master core Python programming before touching ML libraries.", 18);
        LearningTopic m1t1 = addTopic(m1, 1, "Variables, Data Types & Operators", "Python primitives, expressions, and type conversion.", 4, "Practice numeric and string operations.");
        LearningTopic m1t2 = addTopic(m1, 2, "Conditions, Loops & Functions", "Control flow, reusable functions, and list comprehensions.", 6, "Write clean modular helper functions.", m1t1);
        LearningTopic m1t3 = addTopic(m1, 3, "OOP, Exceptions & Modules", "Classes, exception handling, and organizing Python packages.", 8, "Build reusable data-processing classes.", m1t2);

        LearningStage m2 = addStage(mlPath, 2, "Python Libraries", "Manipulate arrays, tables, and visualizations.", 16);
        LearningTopic m2t1 = addTopic(m2, 1, "NumPy", "Vectorized arrays, broadcasting, and linear algebra operations.", 5, "Replace Python loops with NumPy vectorization.", m1t3);
        LearningTopic m2t2 = addTopic(m2, 2, "Pandas", "DataFrames, filtering, groupby, joins, and missing data handling.", 6, "Clean and aggregate real CSV datasets.", m2t1);
        LearningTopic m2t3 = addTopic(m2, 3, "Matplotlib & Seaborn", "Histograms, scatter plots, heatmaps, and exploratory visualization.", 5, "Create an EDA report for a sample dataset.", m2t2);

        LearningStage m3 = addStage(mlPath, 3, "Mathematics for ML", "Understand the math powering ML algorithms.", 18);
        LearningTopic m3t1 = addTopic(m3, 1, "Linear Algebra Basics", "Vectors, matrices, dot products, and eigenvalues.", 6, "Connect matrix multiplication to neural layers.", m2t1);
        LearningTopic m3t2 = addTopic(m3, 2, "Statistics & Probability", "Distributions, variance, Bayes theorem, and hypothesis testing.", 6, "Interpret p-values and confidence intervals.", m2t2);
        LearningTopic m3t3 = addTopic(m3, 3, "Basic Calculus & Gradient Descent", "Derivatives, partial derivatives, chain rule, and optimization.", 6, "Trace gradient descent step-by-step.", m3t1);

        LearningStage m4 = addStage(mlPath, 4, "Machine Learning", "Train, evaluate, and tune classical ML models.", 24);
        LearningTopic m4t1 = addTopic(m4, 1, "Supervised Learning & Regression", "Linear/Ridge/Lasso regression and loss functions.", 6, "Predict housing prices and inspect residuals.", m3t2, m3t3);
        LearningTopic m4t2 = addTopic(m4, 2, "Classification Algorithms", "Logistic regression, Decision Trees, Random Forests, and SVM.", 6, "Build a binary classifier with scikit-learn.", m4t1);
        LearningTopic m4t3 = addTopic(m4, 3, "Unsupervised Learning & Clustering", "K-Means, hierarchical clustering, and PCA dimensionality reduction.", 6, "Segment customers using K-Means.", m4t1);
        LearningTopic m4t4 = addTopic(m4, 4, "Model Evaluation & Validation", "Train/test split, cross-validation, ROC-AUC, precision, recall, F1.", 6, "Diagnose overfitting and underfitting.", m4t2);

        LearningStage m5 = addStage(mlPath, 5, "Deep Learning", "Neural architectures with PyTorch/TensorFlow.", 24);
        LearningTopic m5t1 = addTopic(m5, 1, "Neural Networks & Backpropagation", "Perceptrons, activations, loss functions, and backprop.", 6, "Implement an MLP on tabular/image data.", m4t4);
        LearningTopic m5t2 = addTopic(m5, 2, "TensorFlow or PyTorch", "Tensors, autograd, DataLoaders, and training loops.", 6, "Train a model end-to-end in PyTorch.", m5t1);
        LearningTopic m5t3 = addTopic(m5, 3, "CNN, RNN & Transformers", "Convolutions for vision, sequence models, and self-attention.", 12, "Understand attention mechanisms in Transformers.", m5t2);

        LearningStage m6 = addStage(mlPath, 6, "Generative AI", "Build modern LLM and RAG applications.", 20);
        LearningTopic m6t1 = addTopic(m6, 1, "LLM Fundamentals & Prompt Engineering", "Tokens, context windows, temperature, and structured prompting.", 6, "Design reliable system and few-shot prompts.", m5t3);
        LearningTopic m6t2 = addTopic(m6, 2, "Embeddings & Vector Databases", "Semantic similarity, chunking, and vector indexing.", 7, "Index documents and run semantic search.", m6t1);
        LearningTopic m6t3 = addTopic(m6, 3, "RAG & AI Application Development", "Retrieval-Augmented Generation pipelines and evaluation.", 7, "Build a Q&A assistant over custom docs.", m6t2);

        // 4. Generative AI Developer
        LearningPath genaiPath = createPath(
                "generative-ai-developer",
                "Generative AI Developer",
                "Learn to design, evaluate, and ship LLM-powered apps using APIs, embeddings, vector databases, and RAG architectures.",
                "INTERMEDIATE",
                10
        );
        LearningStage g1 = addStage(genaiPath, 1, "LLM Foundations & APIs", "Understand how LLMs work and how to integrate them reliably.", 14);
        LearningTopic g1t1 = addTopic(g1, 1, "LLM Mechanics & Tokenization", "Transformers, tokens, context limits, and latency/cost tradeoffs.", 6, "Estimate token usage and latency budgets.");
        LearningTopic g1t2 = addTopic(g1, 2, "Prompt Engineering & Structured Outputs", "Few-shot prompting, JSON schemas, and tool calling.", 8, "Enforce valid JSON responses from LLMs.", g1t1);

        LearningStage g2 = addStage(genaiPath, 2, "RAG & Production AI Systems", "Ground LLMs in private data and evaluate quality.", 18);
        LearningTopic g2t1 = addTopic(g2, 1, "Embeddings & Vector Search", "Chunking strategies, cosine similarity, and vector stores.", 9, "Compare chunk sizes for retrieval recall.", g1t2);
        LearningTopic g2t2 = addTopic(g2, 2, "RAG Pipelines & Evaluation", "Hybrid search, citations, hallucination checks, and guardrails.", 9, "Measure faithfulness and answer relevance.", g2t1);

        learningPathRepository.saveAll(List.of(javaPath, pyPath, mlPath, genaiPath));
    }

    private LearningPath createPath(String slug, String title, String desc, String level, int weeks) {
        LearningPath path = new LearningPath();
        path.setSlug(slug);
        path.setTitle(title);
        path.setDescription(desc);
        path.setDifficultyLevel(level);
        path.setEstimatedWeeks(weeks);
        return path;
    }

    private LearningStage addStage(LearningPath path, int order, String title, String desc, int hours) {
        LearningStage stage = new LearningStage();
        stage.setLearningPath(path);
        stage.setStageOrder(order);
        stage.setTitle(title);
        stage.setDescription(desc);
        stage.setEstimatedHours(hours);
        path.getStages().add(stage);
        return stage;
    }

    private LearningTopic addTopic(LearningStage stage, int order, String title, String desc, int hours, String resource, LearningTopic... prereqs) {
        LearningTopic topic = new LearningTopic();
        topic.setLearningStage(stage);
        topic.setTopicOrder(order);
        topic.setTitle(title);
        topic.setDescription(desc);
        topic.setEstimatedHours(hours);
        topic.setResourceSummary(resource);
        for (LearningTopic p : prereqs) {
            topic.getPrerequisites().add(p);
        }
        stage.getTopics().add(topic);
        return topic;
    }

    private void seedQuestions() {
        List<Question> all = new ArrayList<>();

        // JAVA: OOP
        all.add(q("Java", "OOP", DifficultyLevel.BEGINNER,
                "Which OOP principle allows a subclass to provide a specific implementation of a method already defined in its superclass?",
                "Method overriding is runtime polymorphism where a subclass redefines a superclass method with the same signature.",
                "Encapsulation", false, "Method Overriding", true, "Abstraction", false, "Composition", false));
        all.add(q("Java", "OOP", DifficultyLevel.BEGINNER,
                "What is the primary purpose of encapsulation in Java?",
                "Encapsulation bundles data (fields) and methods together while restricting direct access using private fields and public getters/setters.",
                "To speed up compilation", false, "To hide internal state and protect data integrity", true, "To allow multiple inheritance of classes", false, "To eliminate constructors", false));
        all.add(q("Java", "OOP", DifficultyLevel.INTERMEDIATE,
                "Can an interface in Java 8+ contain method implementations?",
                "Since Java 8, interfaces can declare default and static methods with bodies.",
                "No, interfaces can only have abstract methods", false, "Yes, using default and static methods", true, "Only if the interface is marked final", false, "Only private constructors are allowed", false));
        all.add(q("Java", "OOP", DifficultyLevel.INTERMEDIATE,
                "Which keyword prevents a Java class from being subclassed?",
                "Marking a class as final prevents any other class from extending it (e.g., java.lang.String).",
                "static", false, "abstract", false, "final", true, "sealed", false));

        // JAVA: Collections
        all.add(q("Java", "Collections", DifficultyLevel.BEGINNER,
                "Which Collection interface guarantees no duplicate elements?",
                "Set does not allow duplicate elements, whereas List allows duplicates.",
                "List", false, "Set", true, "Queue", false, "ArrayList", false));
        all.add(q("Java", "Collections", DifficultyLevel.INTERMEDIATE,
                "What is the average time complexity of HashMap.get(key) in Java?",
                "HashMap provides O(1) average time complexity for get and put operations when hash collisions are minimal.",
                "O(n)", false, "O(log n)", false, "O(1)", true, "O(n log n)", false));
        all.add(q("Java", "Collections", DifficultyLevel.INTERMEDIATE,
                "Which Map implementation maintains insertion order of keys?",
                "LinkedHashMap maintains a doubly-linked list running through its entries to preserve insertion order.",
                "HashMap", false, "TreeMap", false, "LinkedHashMap", true, "WeakHashMap", false));

        // JAVA: Exception Handling
        all.add(q("Java", "Exception Handling", DifficultyLevel.BEGINNER,
                "Which class is the superclass of all errors and exceptions in Java?",
                "java.lang.Throwable is the root class; Error and Exception both extend Throwable.",
                "Exception", false, "RuntimeException", false, "Throwable", true, "ObjectError", false));
        all.add(q("Java", "Exception Handling", DifficultyLevel.INTERMEDIATE,
                "What is true about try-with-resources in Java?",
                "Any resource implementing AutoCloseable declared in try(...) is automatically closed when the block exits.",
                "It only works with FileInputStream", false, "Resources implementing AutoCloseable are closed automatically", true, "It replaces the catch block completely", false, "It disables checked exceptions", false));
        all.add(q("Java", "Exception Handling", DifficultyLevel.BEGINNER,
                "Which of the following is an unchecked exception in Java?",
                "NullPointerException extends RuntimeException, making it an unchecked exception.",
                "IOException", false, "SQLException", false, "NullPointerException", true, "ClassNotFoundException", false));

        // JAVA: JDBC
        all.add(q("Java", "JDBC", DifficultyLevel.BEGINNER,
                "Why should PreparedStatement be preferred over Statement in JDBC?",
                "PreparedStatement uses parameterized queries, preventing SQL injection and improving query plan reuse.",
                "It skips database authentication", false, "It prevents SQL injection via parameterized queries", true, "It does not require a Connection object", false, "It automatically creates tables", false));
        all.add(q("Java", "JDBC", DifficultyLevel.INTERMEDIATE,
                "Which method on Connection disables auto-commit so multiple SQL statements can form a transaction?",
                "Calling connection.setAutoCommit(false) starts manual transaction control until commit() or rollback() is called.",
                "connection.beginTransaction()", false, "connection.setAutoCommit(false)", true, "statement.lock()", false, "resultSet.freeze()", false));
        all.add(q("Java", "JDBC", DifficultyLevel.BEGINNER,
                "Which JDBC interface represents a table of data returned from executing a SQL query?",
                "ResultSet holds the cursor and rows returned by executeQuery().",
                "DriverManager", false, "PreparedStatement", false, "ResultSet", true, "DataSource", false));

        // JAVA: Spring Boot
        all.add(q("Java", "Spring Boot", DifficultyLevel.BEGINNER,
                "What does @RestController combine in Spring Boot?",
                "@RestController is a convenience annotation combining @Controller and @ResponseBody.",
                "@Service and @Repository", false, "@Controller and @ResponseBody", true, "@Component and @Configuration", false, "@Entity and @Table", false));
        all.add(q("Java", "Spring Boot", DifficultyLevel.INTERMEDIATE,
                "Which layer should contain business logic in a clean Spring Boot architecture?",
                "Controllers handle HTTP mapping/validation, Repositories handle persistence, and Services hold business logic.",
                "Controller", false, "Repository", false, "Service", true, "Entity", false));
        all.add(q("Java", "Spring Boot", DifficultyLevel.INTERMEDIATE,
                "What is the purpose of @RestControllerAdvice in Spring Boot?",
                "@RestControllerAdvice enables global exception handling across all @RestController classes.",
                "Database schema migration", false, "Global exception handling across controllers", true, "JWT token generation", false, "Scheduling cron jobs", false));

        // PYTHON: Variables
        all.add(q("Python", "Variables", DifficultyLevel.BEGINNER,
                "Which of the following Python data types is immutable?",
                "Tuples cannot be modified after creation, unlike lists, dicts, and sets.",
                "list", false, "dict", false, "tuple", true, "set", false));
        all.add(q("Python", "Variables", DifficultyLevel.BEGINNER,
                "What is the output of type(10 / 2) in Python 3?",
                "The / operator always performs true division in Python 3, returning a float (5.0).",
                "<class 'int'>", false, "<class 'float'>", true, "<class 'str'>", false, "<class 'decimal'>", false));
        all.add(q("Python", "Variables", DifficultyLevel.BEGINNER,
                "How does Python determine variable types?",
                "Python is dynamically typed: types are associated with objects at runtime rather than declared on variables.",
                "Static compile-time declarations", false, "Dynamic typing at runtime", true, "Header files", false, "Manual memory pointers", false));

        // PYTHON: Functions
        all.add(q("Python", "Functions", DifficultyLevel.BEGINNER,
                "What does *args allow a Python function to accept?",
                "*args collects any number of extra positional arguments into a tuple.",
                "Only keyword arguments", false, "A variable number of positional arguments", true, "Only integer arguments", false, "Global variables", false));
        all.add(q("Python", "Functions", DifficultyLevel.INTERMEDIATE,
                "Why is using a mutable default argument like def add_item(x, items=[]): discouraged?",
                "Default argument values are evaluated once at function definition time, so the same list is shared across calls.",
                "It causes a SyntaxError", false, "The default list is shared across multiple function calls", true, "Python forbids lists in functions", false, "It slows down imports", false));
        all.add(q("Python", "Functions", DifficultyLevel.BEGINNER,
                "What value does a Python function return if it has no return statement?",
                "Functions without an explicit return statement implicitly return None.",
                "0", false, "False", false, "None", true, "Empty string", false));

        // PYTHON: OOP
        all.add(q("Python", "OOP", DifficultyLevel.BEGINNER,
                "What is the purpose of __init__ in a Python class?",
                "__init__ is the initializer method called automatically when a new instance is created.",
                "To delete an object", false, "To initialize instance attributes when an object is created", true, "To import external modules", false, "To make a class abstract", false));
        all.add(q("Python", "OOP", DifficultyLevel.INTERMEDIATE,
                "What does self represent inside an instance method in Python?",
                "self refers to the specific instance on which the method is being called.",
                "The parent module", false, "The current class instance", true, "A static global dictionary", false, "The garbage collector", false));
        all.add(q("Python", "OOP", DifficultyLevel.INTERMEDIATE,
                "Which function calls a method from the parent class in Python?",
                "super() returns a proxy object that delegates method calls to a parent or sibling class.",
                "parent()", false, "base()", false, "super()", true, "extends()", false));

        // PYTHON: NumPy
        all.add(q("Python", "NumPy", DifficultyLevel.BEGINNER,
                "Why are NumPy arrays faster than standard Python lists for numerical operations?",
                "NumPy arrays store homogeneous data in contiguous memory and execute vectorized C loops.",
                "They use dynamic typing for each element", false, "They use contiguous homogeneous memory and vectorized C operations", true, "They run exclusively on GPUs", false, "They skip floating-point precision", false));
        all.add(q("Python", "NumPy", DifficultyLevel.INTERMEDIATE,
                "What is broadcasting in NumPy?",
                "Broadcasting allows NumPy to perform element-wise operations on arrays with compatible different shapes.",
                "Sending arrays over HTTP", false, "Automatic shape alignment for arithmetic between arrays of different shapes", true, "Converting arrays to JSON", false, "Sorting arrays in parallel", false));
        all.add(q("Python", "NumPy", DifficultyLevel.BEGINNER,
                "Which attribute returns the dimensions (rows, columns) of a NumPy ndarray?",
                "arr.shape returns a tuple representing the size of each dimension.",
                "arr.length", false, "arr.shape", true, "arr.count", false, "arr.type", false));

        // PYTHON: Pandas
        all.add(q("Python", "Pandas", DifficultyLevel.BEGINNER,
                "What are the two primary data structures in Pandas?",
                "Series (1D labeled array) and DataFrame (2D labeled table) are the core Pandas structures.",
                "Array and Matrix", false, "Series and DataFrame", true, "List and Tuple", false, "Table and Cursor", false));
        all.add(q("Python", "Pandas", DifficultyLevel.INTERMEDIATE,
                "Which Pandas accessor selects rows and columns by label?",
                "df.loc[...] selects by label, whereas df.iloc[...] selects by integer position.",
                "df.iloc", false, "df.loc", true, "df.pos", false, "df.idx", false));
        all.add(q("Python", "Pandas", DifficultyLevel.INTERMEDIATE,
                "Which method removes rows containing missing (NaN) values in a DataFrame?",
                "df.dropna() drops rows (or columns with axis=1) containing missing values.",
                "df.fillna()", false, "df.dropna()", true, "df.isna()", false, "df.clean()", false));

        // MACHINE LEARNING: Regression
        all.add(q("Machine Learning", "Regression", DifficultyLevel.BEGINNER,
                "Which problem type is Linear Regression designed to solve?",
                "Linear Regression predicts a continuous numerical target variable.",
                "Predicting discrete categories", false, "Predicting continuous numerical values", true, "Grouping unlabeled data", false, "Dimensionality reduction", false));
        all.add(q("Machine Learning", "Regression", DifficultyLevel.INTERMEDIATE,
                "What does L2 regularization (Ridge Regression) add to the loss function?",
                "Ridge adds a penalty proportional to the sum of squared weights, shrinking large coefficients.",
                "Sum of absolute weights", false, "Sum of squared weights", true, "Number of features", false, "Logarithm of residuals", false));
        all.add(q("Machine Learning", "Regression", DifficultyLevel.INTERMEDIATE,
                "Which metric measures the proportion of variance in the target explained by a regression model?",
                "R-squared (coefficient of determination) indicates how much variance is explained by the model.",
                "Accuracy", false, "R-squared (R2)", true, "F1-Score", false, "Silhouette Score", false));

        // MACHINE LEARNING: Classification
        all.add(q("Machine Learning", "Classification", DifficultyLevel.BEGINNER,
                "Which function maps linear outputs to probabilities between 0 and 1 in Logistic Regression?",
                "The sigmoid function squashes real-valued scores into (0, 1) probabilities.",
                "ReLU", false, "Sigmoid", true, "Euclidean distance", false, "K-Means", false));
        all.add(q("Machine Learning", "Classification", DifficultyLevel.INTERMEDIATE,
                "Why is Random Forest generally less prone to overfitting than a single Decision Tree?",
                "Random Forest averages predictions across many trees trained on bootstrap samples and random feature subsets.",
                "It uses only 1 feature", false, "It ensembles multiple decorrelated trees (bagging)", true, "It never splits nodes", false, "It ignores training labels", false));
        all.add(q("Machine Learning", "Classification", DifficultyLevel.INTERMEDIATE,
                "Which metric is most informative when classes are heavily imbalanced (e.g., 1% fraud)?",
                "Precision, Recall, and F1-Score focus on the minority positive class where accuracy can be misleading.",
                "Raw Accuracy alone", false, "Precision, Recall, and F1-Score", true, "Mean Squared Error", false, "R-squared", false));

        // MACHINE LEARNING: Clustering
        all.add(q("Machine Learning", "Clustering", DifficultyLevel.BEGINNER,
                "Clustering belongs to which category of Machine Learning?",
                "Clustering groups similar data points without labeled targets, making it unsupervised learning.",
                "Supervised learning", false, "Unsupervised learning", true, "Reinforcement learning", false, "Semi-supervised regression", false));
        all.add(q("Machine Learning", "Clustering", DifficultyLevel.INTERMEDIATE,
                "What does the Elbow Method help determine in K-Means clustering?",
                "Plotting inertia (within-cluster sum of squares) vs K helps choose a suitable number of clusters K.",
                "The learning rate", false, "An appropriate number of clusters (K)", true, "The tree depth", false, "The regularization strength", false));
        all.add(q("Machine Learning", "Clustering", DifficultyLevel.INTERMEDIATE,
                "Why is feature scaling important before running K-Means?",
                "K-Means relies on Euclidean distance, so features with larger scales dominate distance calculations.",
                "K-Means requires integer labels", false, "Distance-based algorithms are sensitive to feature magnitude", true, "It reduces the dataset size", false, "It converts text to images", false));

        // MACHINE LEARNING: Model Evaluation
        all.add(q("Machine Learning", "Model Evaluation", DifficultyLevel.BEGINNER,
                "What is overfitting in Machine Learning?",
                "Overfitting occurs when a model learns noise in the training data and performs poorly on unseen test data.",
                "High error on both train and test sets", false, "Low training error but high test error on unseen data", true, "Training too slowly", false, "Using too few features", false));
        all.add(q("Machine Learning", "Model Evaluation", DifficultyLevel.INTERMEDIATE,
                "Why do we use k-fold cross-validation?",
                "k-fold CV evaluates model generalization across multiple train/validation splits to reduce split-dependent variance.",
                "To train on the test set", false, "To get a more reliable estimate of generalization performance", true, "To double the number of features", false, "To avoid preprocessing", false));
        all.add(q("Machine Learning", "Model Evaluation", DifficultyLevel.INTERMEDIATE,
                "What does data leakage mean?",
                "Data leakage happens when information from the test/validation set or future targets leaks into training.",
                "Running out of RAM", false, "Information from outside the training set (like test stats) influencing training", true, "Deleting null rows", false, "Saving a model to disk", false));

        questionRepository.saveAll(all);
    }

    private Question q(
            String tech, String topic, DifficultyLevel level, String text, String explanation,
            String optA, boolean corA,
            String optB, boolean corB,
            String optC, boolean corC,
            String optD, boolean corD) {
        Question q = new Question();
        q.setTechnology(tech);
        q.setTopic(topic);
        q.setDifficultyLevel(level);
        q.setQuestionText(text);
        q.setExplanation(explanation);

        q.getOptions().add(opt(q, "A", optA, corA));
        q.getOptions().add(opt(q, "B", optB, corB));
        q.getOptions().add(opt(q, "C", optC, corC));
        q.getOptions().add(opt(q, "D", optD, corD));
        return q;
    }

    private QuestionOption opt(Question q, String label, String text, boolean correct) {
        QuestionOption o = new QuestionOption();
        o.setQuestion(q);
        o.setOptionLabel(label);
        o.setOptionText(text);
        o.setCorrect(correct);
        return o;
    }
}
