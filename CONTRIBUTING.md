# Guía de contribución

## Flujo de trabajo

1. Crea una rama desde `main` con un nombre descriptivo:
   - `feature/descuento-por-cupon`
   - `fix/validacion-stock-negativo`
   - `docs/actualizar-endpoints`
2. Haz commits pequeños siguiendo [Conventional Commits](https://www.conventionalcommits.org/es/):
   - `feat(products): registrar movimientos de stock`
   - `fix(categories): validar nombre duplicado al editar`
   - `test(products): cubrir edición con SKU repetido`
   - `docs: documentar despliegue en Tomcat`
3. Ejecuta `mvn verify` antes de abrir el Pull Request.
4. Abre el Pull Request hacia `main`. GitHub Actions debe quedar en verde.

## Reglas de código

- **Nombres descriptivos siempre.** Prohibido usar nombres de una letra o abreviaturas (`e`, `x`, `i`, `q`, `tmp`, `obj`, `T`):

  ```java
  // Incorrecto
  catch (Exception e) { ... }
  products.stream().map(p -> p.getName());

  // Correcto
  catch (Exception unexpectedException) { ... }
  products.stream().map(product -> product.getName());
  ```

- **Inyección por constructor** (con `@RequiredArgsConstructor`), nunca `@Autowired` en campos.
- **Un controlador no contiene lógica de negocio**: solo recibe la petición, llama al servicio y devuelve la respuesta.
- **Las reglas de negocio viven en el dominio** (por ejemplo `Product.adjustStock`), no en el controlador.
- **La capa de aplicación depende de interfaces** (`ProductQueryService`, `CategoryCommandService`), no de librerías concretas.
- **Las entidades nunca llegan a las plantillas**: siempre se convierten a un objeto de vista con su mapper.
- **Las excepciones de negocio heredan de `BusinessRuleViolationException`** y las de "no encontrado" de `ResourceNotFoundException`.
- **Nunca subas secretos.** Las claves van en variables de entorno y en `.env`, que está en `.gitignore`.

## Pruebas

- Toda lógica nueva en la capa de aplicación o de dominio lleva prueba unitaria.
- El nombre de la prueba describe el comportamiento: `shouldRejectLoginWhenPasswordDoesNotMatch`.
