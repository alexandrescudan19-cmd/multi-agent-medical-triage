# Medical Triage System

This is a multi-agent medical triage system implemented in Java using the JADE (Java Agent DEvelopment Framework) platform. The application accepts symptoms entered by the user, estimates the urgency level, identifies possible conditions, makes an intermediate clinical decision, and generates a final recommendation.

## Objective

The goal of the project is to simulate an intelligent medical triage workflow in which multiple autonomous agents cooperate to process information about a medical case. The system does not provide a definitive diagnosis and does not replace a medical consultation.

## Features

- Symptom entry through a Swing graphical interface
- Urgency estimation based on symptoms and risk factors
- Possible condition detection using a medical knowledge base and/or local AI
- Intermediate clinical decision making
- Final recommendation for the user
- Local history of evaluated cases
- Optional Ollama support with a local model

## Multi-Agent Architecture

The system contains the following agents:

- `UserAgent` - handles UI interaction and displays the final result
- `CoordinatorAgent` - coordinates message flow between agents
- `TriageAgent` - calculates the urgency of the case
- `KnowledgeAgent` - searches for possible conditions in the knowledge base
- `DecisionMakingAgent` - determines the intermediate clinical decision
- `RecommendationAgent` - generates the final recommendation

Support components:

- `MedicalCase` - shared data model exchanged between agents
- `MedicalCaseRepository` - stores case history on disk
- `MedicalUI` - graphical interface
- `OllamaClient` - optional local AI client
- `Main` - starts the JADE container and agents

## Agent Descriptions

### UserAgent

`UserAgent` is the interface between the user and the multi-agent system. It opens the graphical interface, receives the final evaluated case, displays the result in structured form, and stores the case in the local history through the repository.

### CoordinatorAgent

`CoordinatorAgent` acts as the routing and orchestration component of the system. It receives the medical case and forwards it to the next agent in the analysis pipeline, ensuring that the workflow follows the correct order: triage, knowledge analysis, decision making, and recommendation.

### TriageAgent

`TriageAgent` performs the first clinical evaluation step. It analyzes symptoms and context data such as age, duration, temperature, and chronic conditions, then computes an urgency level and a risk score. It also detects red flags that may indicate a potentially serious case.

### KnowledgeAgent

`KnowledgeAgent` is responsible for medical knowledge matching. It compares the reported symptoms with an internal medical knowledge base and produces one or more plausible conditions. If local AI support is configured, it can also use Ollama to refine the analysis.

### DecisionMakingAgent

`DecisionMakingAgent` produces the intermediate clinical decision. Based on the urgency level, red flags, and possible conditions, it classifies the case into a decision category such as emergency, urgent clinical review, outpatient monitoring, or routine observation.

### RecommendationAgent

`RecommendationAgent` generates the final user-facing recommendation. It converts the internal assessment into a practical next step, such as emergency care, prompt medical review, home monitoring, or symptom observation with safety advice.

## System Flow

1. The user enters symptoms and contextual data.
2. `UserAgent` sends the case to `CoordinatorAgent`.
3. `CoordinatorAgent` forwards it to `TriageAgent`.
4. `TriageAgent` determines urgency.
5. `KnowledgeAgent` identifies possible medical conditions.
6. `DecisionMakingAgent` produces an intermediate clinical decision.
7. `RecommendationAgent` provides the final recommendation.
8. `UserAgent` displays the result and saves the case to history.

## Requirements

- Java 17 or newer
- Maven or IntelliJ IDEA with Maven support
- JADE
- Optional: local Ollama installation and running model

## Project Structure

```text
src/main/java/
  agents/
    CoordinatorAgent.java
    DecisionMakingAgent.java
    KnowledgeAgent.java
    MedicalCase.java
    MedicalCaseRepository.java
    OllamaClient.java
    RecommendationAgent.java
    TriageAgent.java
    UserAgent.java
  org/example/Main.java
  ui/MedicalUI.java
lib/
  jade.jar
data/
  medical-history.txt   (generated automatically)
```

## Local AI Setup with Ollama

The application can use Ollama to generate analyses and recommendations if a local model is available.

### 1. Check that Ollama is running

```powershell
ollama serve
```

Verification:

```powershell
Invoke-WebRequest -UseBasicParsing http://localhost:11434/api/tags
```

### 2. Check the model

The default model used in the project is:

```text
medgemma:4b
```

If it is not available locally:

```powershell
ollama pull medgemma:4b
```

### 3. Configure `.env`

In the `.env` file, add:

```env
OLLAMA_HOST=http://localhost:11434/api/generate
OLLAMA_MODEL=medgemma:4b
```

## Running the Application

### From IntelliJ IDEA

1. Open the project.
2. Reimport Maven if needed.
3. Make sure the project JDK is set to Java 17+.
4. Run `org.example.Main`.

### From the terminal

```powershell
mvn clean package
```

Then run the application from IntelliJ or from your Java runtime environment using `org.example.Main`.

## Test Inputs

Example of a mild case:

- Symptoms: `mild cough, sore throat, fatigue`
- Age: `24`
- Duration: `2 days`
- Temperature: `36.8`
- Chronic conditions: `none`

Example of an urgent case:

- Symptoms: `chest pain, shortness of breath, sweating`
- Age: `58`
- Duration: `6 hours`
- Temperature: `37.2`
- Chronic conditions: `hypertension`

## Persistence

The case history is automatically saved in:

```text
data/medical-history.txt
```

This file is generated automatically when the application runs.

## Important Note

The system is educational and demonstrative. The results are indicative and must not be treated as a definitive medical diagnosis.

## Library Note

The project includes a local `jade.jar` in the `lib/` folder to simplify execution in the current environment.
