# Mini Proyecto: Higher Order Functions en Criptografía

## Descripción

Este proyecto implementa un motor de cifrado utilizando funciones de orden superior en Scala. Se aplican dos métodos de cifrado (César y XOR) mediante funciones pasadas como parámetros, con manejo de excepciones usando `Try`.

---

## 1) Implementación de Funciones

### Función de orden superior: `procesar_mensaje`

La función recibe tres parámetros:
- **Mensaje** (`String`): el texto a cifrar
- **Clave** (`Int`): el desplazamiento (César) o la clave XOR
- **Función de cifrado** (`(Char, Int) => Char`): una función que sirve para tranformar cada caracter

La función aplica `map` sobre el mensaje y envuelve todo en un `Try` para capturar excepciones.

```scala
import scala.util.Try

def procesar_mensaje(mensaje: String, clave: Int, cifrar: (Char, Int) => Char): Try[String] = {
  Try {
    if (mensaje == null || mensaje.isEmpty) throw new IllegalArgumentException("El mensaje está vacío o es nulo")
    mensaje.map(c => cifrar(c, clave))
  }
}
```

**¿Por qué es una función de orden superior?**

Porque recibe otra función (`cifrar`) como parámetro, necesario para no modificar la funcion principal y facilitando su uso.

---

### Función César (cifrado por desplazamiento)

**Fórmula:** `E(x, k) = (pos(x) + k) mod 26`

```scala
def cesar(c: Char, k: Int): Char = {
  if (c < 'A' || c > 'Z') throw new IllegalArgumentException(s"Carácter no válido: '$c' (solo letras mayúsculas A-Z)")
  if (k > 100) throw new IllegalArgumentException(s"Clave inválida: $k (debe ser menor a 100)")
  ('A' + ((c - 'A' + k) % 26 + 26) % 26).toChar
}
```

**Validaciónes que tiene la función:**
- Rechaza caracteres que no sean letras mayúsculas (espacios, las minúsculas los números o símbolos)
- Rechaza claves mayores a 100, si es grande lanza un error
- El `+ 26` antes del `% 26` permite manejar claves negativas (necesario para el descifrado con k = -3)

---

### Función XOR (cifrado lógico)

**Fórmula:** `E(x, k) = ASCII(x) ⊕ k`

La función aplica XOR a nivel de bits entre el código del carácter y la clave, usando el operador `^`.

```scala
def xor(c: Char, k: Int): Char = {
  if (k < 0 || k > 127) throw new IllegalArgumentException(s"Clave inválida para XOR: $k (debe estar entre 0 y 127)")
  (c ^ k).toChar
}
```

---

## 2) Pruebas de Cifrado y Descifrado

### Caso 1: Cifrado César

**Cifrar la palabra "FUNCIONAL" con clave k = 3:**
```scala
procesar_mensaje("FUNCIONAL", 3, cesar)
// Resultado: Success(IXQFLRQDO)
```

**Descifrar con clave k = -3 (lógica inversa):**
```scala
procesar_mensaje("IXQFLRQDO", -3, cesar)
// Resultado: Success(FUNCIONAL)
```

### Captura Caso Cesar

<img width="578" height="235" alt="captura_cesar" src="https://github.com/user-attachments/assets/ca3b5a95-4cc3-4b9b-8b63-29f8fff80a12" />

---

### Caso 2: Cifrado XOR

**Cifrar "scala" con clave k = 5:**
```scala
procesar_mensaje("scala", 5, xor)
// Resultado: Success(vfdid)
```

**Volver a aplicar la función con el resultado y la misma clave k = 5:**
```scala
procesar_mensaje("vfdid", 5, xor)
// Resultado: Success(scala)
```

**Paso detallado para la primera letra 's':**
- Código ASCII de 's': 115
- En código Scala: `115 ^ 5`
- Representación binaria 's': `0111 0011`
- Representación binaria 5: `0000 0101`
- Operación XOR (⊕): `0111 0110` (decimal 118)
- Carácter ASCII 118: 'v'

**Tabla completa de transformación:**

| Carácter | ASCII | XOR 5 (cálculo) | Res. ASCII | Cifrado |
|---|---|---|---|---|
| s | 115 | 115 ⊕ 5 | 118 | v |
| c | 99 | 99 ⊕ 5 | 102 | f |
| a | 97 | 97 ⊕ 5 | 100 | d |
| l | 108 | 108 ⊕ 5 | 105 | i |
| a | 97 | 97 ⊕ 5 | 100 | d |

**Resultado final:** "vfdid"

### Captura Caso XOR

<img width="585" height="213" alt="captura_xor" src="https://github.com/user-attachments/assets/337b9005-47a7-492e-9e0d-1dd93ef763ab" />

---

## 3) Manejo de Errores

### Pruebas con César

**1. Carácter no soportado ("ESTÁ ROTO"):**
```scala
procesar_mensaje("ESTÁ ROTO", 4, cesar)
// Resultado: Failure(java.lang.IllegalArgumentException: Carácter no válido: 'Á' (solo letras mayúsculas A-Z))
```

**2. Clave muy alta (k = 180):**
```scala
procesar_mensaje("FUNCIONAL", 180, cesar)
// Resultado: Failure(java.lang.IllegalArgumentException: Clave inválida: 180 (debe ser menor a 100))
```

**3. Mensaje vacío:**
```scala
procesar_mensaje("", 3, cesar)
// Resultado: Failure(java.lang.IllegalArgumentException: El mensaje está vacío o es nulo)
```

**4. Mensaje nulo:**
```scala
procesar_mensaje(null, 3, cesar)
// Resultado: Failure(java.lang.IllegalArgumentException: El mensaje está vacío o es nulo)
```

### Errores y Failure con Cesar

<img width="808" height="318" alt="errores_cesar" src="https://github.com/user-attachments/assets/d32cb57d-8c17-4bc0-bf3f-3f37ded17421" />

### Pruebas con XOR

**1. Mensaje con caracteres especiales (XOR los soporta):**
```scala
procesar_mensaje("hola mundo! c´omo éstas", 5, xor)
// Resultado: Success(mjid%hpkaj$%f±jhj%ìvqdv)
```

**2. Mensaje vacío:**
```scala
procesar_mensaje("", 5, xor)
// Resultado: Failure(java.lang.IllegalArgumentException: El mensaje está vacío o es nulo)
```

**3. Clave inválida (k = 200, fuera del rango ASCII):**
```scala
procesar_mensaje("scala", 200, xor)
// Resultado: Failure(java.lang.IllegalArgumentException: Clave inválida para XOR: 200 (debe estar entre 0 y 127))
```

### Success y Failure con XOR

<img width="817" height="234" alt="succes_failure_XOR" src="https://github.com/user-attachments/assets/89fbf514-e3f1-4d30-a22a-09b0e48b3dc8" />

**Por qué no dio error en la función XOR con caracteres especiales?:** Porque esta función trabaja a nivel de bits sobre el código del carácter, así que `c ^ k` siempre se puede calcular sin importar si el carácter es una letra, un espacio, un símbolo o una tilde. Por el otro lado, la función César depende del alfabeto (solo A-Z) y por eso necesita validación de caracteres. Sin embargo, XOR sí valida la clave: debe estar en el rango ASCII (0-127), y si se pasa de ese rango lanza un `Failure` con `IllegalArgumentException`.

---

### Captura general del código

<img width="2420" height="1122" alt="codigo" src="https://github.com/user-attachments/assets/a218dc02-c421-48bb-abdb-3d6e832400a2" />

---

## Preguntas para Reflexionar

### 1. ¿Por qué el método XOR es su propia función inversa utilizando el mismo operador `^`, mientras que el César requiere invertir el signo de la clave?

XOR tiene la propiedad `(x ⊕ k) ⊕ k = x`. Al aplicar XOR dos veces con la misma clave, los bits se cancelan y se recupera el valor original. 
En cambio, césar es una suma modular: `(pos + k) mod 26`. Para revertirla hay que restar, osea usar una clave negativa

### 2. ¿Qué ventajas ofrece el uso de `map` sobre un bucle `for` tradicional en este contexto?

- **Inmutabilidad:** `map` no modifica el mensaje original, devuelve una nueva cadena. Un bucle `for` con variables mutables puede causar efectos secundarios, por eso para este caso es mejor la manera funcional
- **Concisión:** `map` expresa el "qué" (transformar cada carácter) sin el "cómo" (iterar con índice).
- **Composición:** `map` se puede usar fácilmente con otras operaciones funcionales (`filter`, `flatMap`).
- **Paralelización:** al ser inmutable, `map` puede ejecutarse sin riesgo de que se cambie el dato o modfique otro.

### 3. ¿Cómo ayuda el tipado estático a prevenir errores al pasar funciones como argumentos?

La firma `(Char, Int) => Char` obliga a que la función recibida:
- Reciba exactamente un `Char` y un `Int` (no se puede pasar una función que reciba `String`)
- Devuelva exactamente un `Char` (no se puede devolver `Int` o `String`)

Si se pasa una función con tipo incorrecto, el compilador de Scala rechaza el código **antes de ejecutarlo**, evitando errores en tiempo de ejecución.

---

## Conclusión

Este mini proyecto demuestra el uso de funciones de orden superior en Scala. Al pasar funciones como parámetros se logra:
- **Flexibilidad:** la misma función `procesar_mensaje` sirve para César y XOR sin modificar su código.
- **Robustez:** el uso de `Try` captura excepciones y evita que el programa explote
- **Concisión:** las funciones expresan la lógica de cifrado en pocas líneas.
