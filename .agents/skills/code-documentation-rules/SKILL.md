---
name: code-documentation-rules
description: Enforce documentation standards for newly added or substantially changed Java source files, including class headers, interface methods, abstract-class helpers, entity fields, and utility methods. Use when creating or reviewing Java classes, interfaces, abstract classes, entities, DTOs, VOs, converters, services, mappers, controllers, or utility classes in this project.
---

# Code Documentation Rules

Apply these rules whenever adding a Java source file or adding a class, method, or field to an existing Java source
file. Preserve project formatting and use Javadoc for documentation.

## Class Headers

Add a class-level Javadoc to every class, interface, enum, record, and annotation type. Include a concise responsibility
description, `@author` (use `hk` unless the package has an established author), and `@date` in `yyyy-MM-dd HH:mm:ss`
format.

## Interface Methods

Document every method declared in an interface. Describe behavior and document each parameter, return value, and exposed
exception.

## Abstract Classes

Document every private or protected method declared in an abstract class. Explain the helper's purpose and document
parameters, return values, and exceptions. Public/protected extension points also need a clear contract.

## Entities, DTOs, and VOs

Add a field-level Javadoc to every property in entity classes and data model classes, including DTOs, VOs,
request/response models, and nested model types. State the business meaning, not merely the Java type. Document
non-obvious constants as well.

```java
/** System identifier owning this resource. */
private Long systemId;
```

## Utility Classes

Document every utility method, including private helpers. State inputs, output, and important edge-case behavior. Add a
class-level Javadoc and follow the existing project convention for preventing instantiation.

## Completion Check

Before finishing a change, inspect every newly added or modified Java type for the class header, interface methods,
abstract/utility helpers, and entity/DTO/VO fields. Confirm `@author` and `@date` are present and accurate. Do not
replace individual comments with one generic group comment. Reapply comments after code generation.
