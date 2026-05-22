package university.utils;

import university.enums.Language;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

public class I18n {

    private static Language current = Language.EN;
    private static final Map<String, Map<Language, String>> STRINGS = new HashMap<>();

    static {
        add("welcome",           "Қош келдіңіз",       "Welcome",              "Добро пожаловать");
        add("goodbye",           "Сау болыңыз",        "Goodbye",              "До свидания");
        add("login.prompt",      "Логин енгізіңіз:",   "Enter login:",         "Введите логин:");
        add("password.prompt",   "Пароль енгізіңіз:",  "Enter password:",      "Введите пароль:");
        add("auth.failed",       "Аутентификация сәтсіз аяқталды", "Authentication failed", "Ошибка аутентификации");
        add("menu.courses",      "Курстар",            "Courses",              "Курсы");
        add("menu.marks",        "Бағалар",            "Marks",                "Оценки");
        add("menu.transcript",   "Транскрипт",         "Transcript",           "Транскрипт");
        add("menu.messages",     "Хабарламалар",       "Messages",             "Сообщения");
        add("menu.news",         "Жаңалықтар",         "News",                 "Новости");
        add("menu.research",     "Зерттеу",            "Research",             "Исследования");
        add("menu.logout",       "Шығу",               "Logout",               "Выйти");
        add("menu.back",         "Артқа",              "Back",                 "Назад");
        add("menu.exit",         "Жабу",               "Exit",                 "Выход");
        add("error.notfound",    "Табылмады",          "Not found",            "Не найдено");
        add("error.noperm",      "Рұқсат жоқ",        "No permission",        "Нет доступа");
        add("action.success",    "Сәтті орындалды",    "Success",              "Успешно");
        add("action.failed",     "Сәтсіз аяқталды",   "Failed",               "Ошибка");
        add("label.name",        "Аты",                "Name",                 "Имя");
        add("label.gpa",         "ОБК",                "GPA",                  "СБ");
        add("label.credits",     "Кредиттер",          "Credits",              "Кредиты");
        add("label.major",       "Мамандық",           "Major",                "Специальность");
        add("label.language",    "Тіл",                "Language",             "Язык");
        add("label.teacher",     "Оқытушы",            "Teacher",              "Преподаватель");
        add("label.student",     "Студент",            "Student",              "Студент");
        add("label.course",      "Курс",               "Course",               "Курс");
        add("label.grade",       "Баға",               "Grade",                "Оценка");
        add("choose.option",     "Опцияны таңдаңыз:",  "Choose an option:",    "Выберите опцию:");
        add("input.invalid",     "Жарамсыз енгізу",    "Invalid input",        "Неверный ввод");
    }

    private static void add(String key, String kz, String en, String ru) {
        Map<Language, String> map = new EnumMap<>(Language.class);
        map.put(Language.KZ, kz);
        map.put(Language.EN, en);
        map.put(Language.RU, ru);
        STRINGS.put(key, map);
    }

    public static void setLanguage(Language lang) {
        current = lang;
        System.out.println("[I18n] Language set to: " + lang);
    }

    public static Language getLanguage() {
        return current;
    }

    public static String t(String key) {
        Map<Language, String> map = STRINGS.get(key);
        if (map == null) return key;
        return map.getOrDefault(current, key);
    }

    public static void print(String key) {
        System.out.println(t(key));
    }
}