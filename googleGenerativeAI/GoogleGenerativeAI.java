package com.Locadora.googleGenerativeAI;

import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;
import io.github.cdimascio.dotenv.Dotenv;

import java.util.Scanner;


public class GoogleGenerativeAI {
    private static final Dotenv dotenv = Dotenv.load();
    private static final String API = dotenv.get("GOOGLE_API_KEY");
    String modelId = "gemini-2.5-flash";
    Scanner sc = new Scanner(System.in);
    private final Client client;

    public GoogleGenerativeAI(){
        this.client = Client.builder()
                .apiKey(API)
                .build();
    }

    public String geminiAI() {
        System.out.println("Digite o que voce quer perguntar para a AI");
        String prompt = sc.nextLine();

            try {
                String systemPrompt = "Você é um assistente virtual de um sistema de locadora de carros chamado SistemaLocadora. " +
                        "Você deve responder apenas perguntas relacionadas ao sistema, como: buscar clientes por CPF, " +
                        "alugar veículos, devolver veículos, cadastrar clientes, listar veículos, etc. " +
                        "Se o usuário perguntar algo fora do contexto da locadora, redirecione-o para as funcionalidades do sistema. " +
                        "Seja objetivo e direto nas respostas.";

            // Usa o 'client' da classe que já tem a API KEY
            GenerateContentResponse response = client.models.generateContent(
                    modelId,
                    systemPrompt  + "\n\nPergunta do usuário " + prompt,
                    null
            );
            return "Gemini Response: " + response.text();
        } catch (Exception e) {
            return e.getMessage();
        }
    }
}
