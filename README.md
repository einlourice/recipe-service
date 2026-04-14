## Building the Application

```bash
./mvnw clean install
```

## Running Tests

The project includes unit tests and integration tests. Run them using:

```bash
./mvnw test
```

## Running the Application

After successful build, you can run the application using:

```bash
./mvnw spring-boot:run  
```
## OpenAPI Documentation
Full API documentation http://localhost:8080/swagger-ui/index.html

![Alt Text](./image/docs.png)

## How to Recipe API
### Creating a recipe
```
POST localhost:8080/api/recipes/v1
{
  "title": "Grilled Chicken",
  "vegetarian": false,
  "servings": 4,
  "ingredients": [
    "Chicken", "Salt", "Pepper", "Oil"
  ],
  "instructions": "Marinate and grill for 20 minutes."
}
```
### Fetching a recipe by id
```
GET localhost:8080/api/recipes/v1/{id}
```
### Deleting a recipe by id
```
Delete localhost:8080/api/recipes/v1/{id}
```
### Updating an existing recipe
```
POST localhost:8080/api/recipes/v1/{id}
{
  "title": "Grilled Banana",
  "vegetarian": false,
  "servings": 1,
  "ingredients": [
    "Banana", "Salt", "Pepper", "Oil"
  ],
  "instructions": "Marinate and grill for 20 minutes."
}
```
### Fetching the recipe by criteria
```
GET localhost:8080/api/recipes/v1?includeIngredients=Pasta&includeIngredients=Cheese
```
Please check the OpenAPI spec for all possible criteria options
