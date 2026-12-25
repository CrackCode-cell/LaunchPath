# API Error Handling

## Overview

LaunchPath uses Spring's centralized `GlobalExceptionHandler`, implemented
with `@RestControllerAdvice`, to return consistent JSON responses for
several application-level errors.

The response uses this structure:

```json
{
  "message": "Error description",
  "validationErrors": {}
}
