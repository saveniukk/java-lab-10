package task1;

import java.lang.reflect.Field;
import java.util.Scanner;

public class ReflectionDemo {
    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);

        String literalString = "Hello";

        System.out.print("Введіть будь-яке слово: ");
        String inputString = scanner.next();

        System.out.println("\nLiteral: " + literalString);
        System.out.println("Input: " + inputString);

        System.out.print("\nВведіть нове значення для підміни: ");
        String replacement = scanner.next();

        modifyString(literalString, replacement);
        modifyString(inputString, replacement);

        System.out.println("\nРезультат:");
        System.out.println("Literal: " + literalString);
        System.out.println("Input: " + inputString);

        System.out.println("Hello");
    }

    private static void modifyString(String target, String newValue) throws Exception {
        Field valueField = String.class.getDeclaredField("value");

        valueField.setAccessible(true);

        Object value = valueField.get(target);

        if (value instanceof char[]) {
            valueField.set(target, newValue.toCharArray());
        } else if (value instanceof byte[]) {
            valueField.set(target, newValue.getBytes());
        }
    }
}
