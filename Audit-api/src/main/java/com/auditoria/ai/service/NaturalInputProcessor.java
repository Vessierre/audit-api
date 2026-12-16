package com.auditoria.ai.service;

import com.auditoria.ai.dto.SourceRequest;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.URISyntaxException;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class NaturalInputProcessor {

    private static final Pattern URL_PATTERN = Pattern.compile("https?://[^\\s<>()]+", Pattern.CASE_INSENSITIVE);
    private static final String QUESTIONNAIRE_SOURCE = "questionnaire";
    private static final String MEETING_SOURCE = "meeting";
    private static final String QUESTIONNAIRE_LINK = "[Questionário de Avaliação de Controle Interno]";
    private static final String MEETING_LINK = "[reunião preliminar]";
    private static final String RESPONSE_TEMPLATE = """
            **Entendimento do Controle Interno**

            A identificação dos controles internos está inserida no papel de trabalho \"[Questionário de Avaliação de Controle Interno]\" e a avaliação dos riscos de controle constam da \"Matriz de Riscos e Controles - MRC\". As informações coletadas sobre o processo de trabalho constam das atas de [reunião preliminar] e de reunião para mapeamento do processo.
            """.stripTrailing();

    public ProcessedNaturalInput process(String entrada) {
        String normalized = entrada.replace("\\\\://", "://");
        Matcher matcher = URL_PATTERN.matcher(normalized);
        List<SourceRequest> sources = new ArrayList<>();
        StringBuffer textWithoutUrls = new StringBuffer();
        int previousUrlEnd = 0;

        while (matcher.find()) {
            String url = trimTrailingPunctuation(matcher.group());
            if (isHttpUrl(url)) {
                String sourceName = identifySource(normalized.substring(previousUrlEnd, matcher.start()));
                String description = QUESTIONNAIRE_SOURCE.equals(sourceName)
                        ? "Questionário de Avaliação de Controle Interno"
                        : "Reunião Preliminar";
                sources.add(new SourceRequest(
                        description,
                        sourceName,
                        url
                ));
                String originalUrlWithPunctuation = url + matcher.group().substring(url.length());
                matcher.appendReplacement(
                        textWithoutUrls,
                        Matcher.quoteReplacement(originalUrlWithPunctuation)
                );
            } else {
                matcher.appendReplacement(textWithoutUrls, Matcher.quoteReplacement(matcher.group()));
            }
            previousUrlEnd = matcher.end();
        }
        matcher.appendTail(textWithoutUrls);

        return new ProcessedNaturalInput(textWithoutUrls.toString(), sources);
    }

    public String buildStandardResponse(String entrada) {
        List<SourceRequest> sources = process(entrada).sources();
        if (sources.size() != 2) {
            throw new IllegalArgumentException("Informe exatamente os links do questionário e da reunião preliminar.");
        }

        String questionnaireUrl = null;
        String meetingUrl = null;
        for (SourceRequest source : sources) {
            if (QUESTIONNAIRE_SOURCE.equals(source.nome())) {
                questionnaireUrl = source.url();
            } else if (MEETING_SOURCE.equals(source.nome())) {
                meetingUrl = source.url();
            }
        }

        if (questionnaireUrl == null || meetingUrl == null) {
            throw new IllegalArgumentException("Cada URL deve estar identificada explicitamente com sua fonte.");
        }

        return RESPONSE_TEMPLATE
                .replace(QUESTIONNAIRE_LINK, "[Questionário de Avaliação de Controle Interno](" + questionnaireUrl + ")")
                .replace(MEETING_LINK, "[reunião preliminar](" + meetingUrl + ")");
    }

    private String identifySource(String context) {
        String normalizedContext = Normalizer.normalize(context, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "")
                .toLowerCase(Locale.ROOT);
        boolean isQuestionnaire = normalizedContext.contains("questionario de avaliacao de controle interno")
                || normalizedContext.contains("questionario de avaliacao do controle interno");
        boolean isMeeting = normalizedContext.contains("reuniao preliminar");

        if (isQuestionnaire == isMeeting) {
            throw new IllegalArgumentException("Cada URL deve estar identificada explicitamente com sua fonte.");
        }
        return isQuestionnaire ? QUESTIONNAIRE_SOURCE : MEETING_SOURCE;
    }

    private String trimTrailingPunctuation(String url) {
        return url.replaceFirst("[.,;:!?]+$", "");
    }

    private boolean isHttpUrl(String value) {
        try {
            URI uri = new URI(value);
            return uri.getHost() != null && ("http".equalsIgnoreCase(uri.getScheme())
                    || "https".equalsIgnoreCase(uri.getScheme()));
        } catch (URISyntaxException exception) {
            return false;
        }
    }

    public record ProcessedNaturalInput(String text, List<SourceRequest> sources) {
    }
}
