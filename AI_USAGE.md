# AI usage

## Setup

I used Claude Code as a single main agent, with subagents for separate steps. The workflow follows the open-source
Superpowers plugin. I review every change myself.

1. **Brainstorming** – I go through the requirements with the agent and settle the design.
2. **Spec** – a short spec with the decisions and the behaviours to test.
3. **Plan** – an implementation plan split into small steps, written from the spec.
4. **Implementation** – a subagent writes the code from the plan, tests first.
5. **Review** – an independent agent checks the code for bugs, missing tests and needless complexity.

## Models

- Claude Opus 5.5 for the main agent and the implementation.
- Claude Sonnet 5.5 for the review agent.

## Cost

Claude subscription, no separate API spend; roughly $5–15 at API prices.
