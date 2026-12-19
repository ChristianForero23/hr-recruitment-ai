package com.contoso.survey.survey_main.utils;

import java.text.MessageFormat;

public enum MessagesEnum {
    Greeting("Hello 🖐️, greetings from the multinational company Contoso. We are pleased to have received your application for the {0} position. To give you a faster experience in our selection process, we will now ask you a few additional questions related to the vacancy.");

    private final String template;

    MessagesEnum(String template) {
        this.template = template;
    }

    public String get(Object... params) {
        return MessageFormat.format(template, params);
    }
}
