---
id: design-system
title: Design system
sidebar_position: 4
---

# Design System

The **DHIS2 Mobile UI Library** is built upon the [DHIS2 Mobile Design System Figma library](https://www.figma.com/community/file/1423970586603523207/dhis2-mobile-design-system). This design system offers a comprehensive set of guidelines, components, and best practices to ensure consistency and enhance user experience across all DHIS2 mobile applications.

![](resources/design-system.png)

---

## Overview

The design system encompasses a wide array of elements that contribute to a cohesive and intuitive user interface. Below is an organized list of the key components and design principles included in the system:

### Foundations

1. **Color**: A curated palette of neutral colors used consistently throughout the UI to convey meaning and improve usability.
2. **Elevation**: Guidelines for applying shadows and depth effects to create a visual hierarchy and indicate interactivity.
3. **Icons**: A standardized set of icons representing common actions, objects, and statuses to enhance recognition and reduce cognitive load.
4. **Typography**: Consistent font styles and text hierarchies for headings, body text, and captions to improve readability and accessibility.
5. **Shape**: Principles for using shapes, such as rounded corners and specific aspect ratios, to maintain a consistent look and feel.

### Components

7. **Badges**: Small indicators that display numerical values or statuses, often attached to icons or avatars.
8. **Bottom Sheets**: Modal surfaces that slide up from the bottom of the screen to present supplementary content or actions without navigating away.
9. **Buttons**: Interactive elements that trigger actions, available in various styles like text, outlined, and contained buttons.
10. **Checkboxes**: Controls that allow users to select one or multiple options from a list, indicating selection with a checkmark.
11. **Chips**: Compact elements representing inputs, attributes, or actions, often used for filters or selections.
12. **Forms**: Structured layouts for data entry, including input fields, dropdowns, and validation messages. They allow easily capture data for all the data entry types in the DHIS2 world.
13. **Indicators**: Used to provide specific information like feedback or program indicators.
14. **Info Bar**: A horizontal component that displays brief messages, alerts, or notifications to the user.
15. **Navigation Bar**: A bar located at the bottom of the screen for primary navigation between app sections.
16. **Progress Indicators**: Linear and circular indicators that show the progress of a task or process.
17. **Radio Buttons**: Controls that allow users to select a single option from a set, displaying the selection with a filled circle.
18. **Lists**: Organized collections of items, and cards to display text, images, or interactive elements, ready for DHIS2 objects.
19. **Menu**: A list of options or actions presented contextually or via a dedicated button, often used for secondary navigation.
20. **Search Bar**: An input field where users can enter queries to search and filter content within the app.
21. **Sections**: Divisions within a page or screen that group related content or functionality together.
22. **Snackbar**: Temporary messages that appear at the bottom of the screen to provide brief feedback about an operation.
23. **Switches**: Toggles that allow users to turn options or settings on or off, indicating the current state immediately.
24. **Tags**: Labels used to categorize, organize, or filter content, displayed as small, rounded rectangles.
25. **Top Bar**: The header area at the top of the screen, usually containing the app title, navigation controls, and action items.

---

## Getting Started

To incorporate the DHIS2 Mobile Design System into your project:

1. **Explore the Figma Library**: Familiarize yourself with the available components and styles by accessing the [Figma library](https://www.figma.com/community/file/1423970586603523207/dhis2-mobile-design-system).
2. **Use the Figma Library for Mock-ups and Prototypes**: Before starting development, you can utilize the Figma library to create mock-ups and prototypes. This allows you to visualize the app's design and functionality, facilitating better planning and collaboration among team members.
2. **Follow the Guidelines**: Apply the design principles and component guidelines to ensure a consistent and user-friendly interface.
3. **Maintain Accessibility**: Ensure all design elements meet accessibility standards for color contrast, font sizes, and interactive elements.
4. **Collaborate and Contribute**: Share feedback, suggest improvements, or contribute new components to help evolve the design system.

---

## Stability

The `designsystem` module uses a Compose compiler stability configuration (`designsystem/stability_config.conf`) so that components can skip recomposition when their inputs have not changed. The following types are treated as stable:

- Kotlin collections (`List`, `Map`, `Set`, …)
- `IntRange`
- `androidx.compose.ui.autofill.ContentType`

This is a contract with callers: **do not mutate a collection after passing it to a design system component**. Pass immutable instances (e.g. `listOf(...)`, `map { ... }`), and to update the UI pass a new instance instead of modifying an existing `MutableList`/`MutableMap` in place. Otherwise, the component may skip recomposition and show stale data.

---

For more information or feedback, please visit the [DHIS2 Community of Practice](https://community.dhis2.org/c/development/10).

---