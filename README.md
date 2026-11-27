# Mini Proyecto: Higher Order Functions en Criptografía

## Descripción

Este proyecto implementa un motor de cifrado utilizando funciones de orden superior en Scala. Se aplican dos métodos de cifrado (César y XOR) mediante lambdas pasadas como parámetros, con manejo de excepciones usando `Try`.

---

## 1) Implementación de Funciones

### Función de orden superior: `procesar_mensaje`

La función recibe tres parámetros:
- **Mensaje** (`String`): el texto a cifrar
- **Clave** (`Int`): La clave XOR para cifrar
- **Función de cifrado** (`(Char, Int) => Char`): una lambda que sirve para tranformar cada caracter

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

## Porque recibe otra función (`cifrar`) como parámetro, necesario para no modificar la funcion principal y facilitando su uso.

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

<img width="813" height="299" alt="Manejo_errores_cesar" src="https://github.com/user-attachments/assets/bae98b0b-2d22-44e1-a13e-91eab30d1e95" />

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

<img width="653" height="220" alt="caputra_succes_XOR" src="https://github.com/user-attachments/assets/fc8fdda6-8ec2-4ada-9519-028ee4be246b" />

**Por qué no dio error en la lambda XOR?:** Porque esta función trabaja a nivel de bits sobre el código del carácter, así que `c ^ k` siempre se puede calcular, por el otro lado, la función Cesar depende del alfabeto y por eso necesita validación

---

### Captura general del código

<img width="2258" height="914" alt="codigo_en_general" src="https://github.com/user-attachments/assets/2fe6dd22-d8d0-45cd-9da7-09dd2c1133d0" />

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
