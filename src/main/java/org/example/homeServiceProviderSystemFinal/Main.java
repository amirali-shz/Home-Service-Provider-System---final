package org.example.homeServiceProviderSystemFinal;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        List<Integer> numbers = List.of(1,2,3,4,5,6,7,8,9,10);
        numbers.stream()
               // .filter(number -> number % 2 == 0)
                .mapMulti((request, chain) -> {
                    if (request % 2 == 0) {
                        //chain.accept(request);
                    }
                })
                .forEach(System.out::println);

    }
}
