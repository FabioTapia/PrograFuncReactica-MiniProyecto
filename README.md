# Mini Proyecto: Higher Order Functions en Criptografía

## Descripción

Este proyecto implementa un motor de cifrado utilizando funciones de orden superior en Scala. Se aplican dos métodos de cifrado (César y XOR) mediante lambdas pasadas como parámetros, con manejo de excepciones usando `Try`.

---

## Actividad 1: Implementación de Funciones

### Función de orden superior: `procesar_mensaje`

La función recibe tres parámetros:
- **Mensaje** (`String`): el texto a cifrar
- **Clave** (`Int`): La clave XOR para cifrar
- **Función de cifrado** (`(Char, Int) => Char`): una lambda que sirve para tranformar cada caracter

La función aplica `map` sobre el mensaje y envuelve todo en un `Try` para capturar excepciones.

```scala
import scala.util.Try

def procesar_mensaje(mensaje: String, clave: Int, cifrar: (Char, Int) => Char): Try[String] = {
  Try(mensaje.map(c => cifrar(c, clave)))
}
```

**¿Por qué es una función de orden superior?**
Porque recibe otra función (`cifrar`) como parámetro, necesario para no modificar la funcion principal y facilitando su uso.
---

### Lambda César (cifrado por desplazamiento)

**Fórmula:** `E(x, k) = (pos(x) + k) mod 26`

```scala
val cesar: (Char, Int) => Char = (c, k) => {
  if (!c.isUpper) throw new IllegalArgumentException(s"Carácter no válido: '$c' (solo letras mayúsculas)")
  if (k > 100) throw new IllegalArgumentException(s"Clave inválida: $k (debe ser menor a 100)")
  ('A' + (c - 'A' + k) % 26).toChar
}
```

**Validaciónes que tiene la lambda:**
- Rechaza caracteres que no sean letras mayúsculas (espacios, las minúsculas los números o símbolos)
- Rechaza claves mayores a 100, si es grande lanza un error

---

### Lambda XOR (cifrado lógico)

**Fórmula:** `E(x, k) = ASCII(x) ⊕ k`

La lambda aplica XOR a nivel de bits entre el código del carácter y la clave, usando el operador `^`.

```scala
val xor: (Char, Int) => Char = (c, k) => (c ^ k).toChar
```

---

## Actividad 2: Pruebas de Cifrado y Descifrado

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

![Captura César](img/captura_cesar.png)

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

**Explicación:** XOR tiene la propiedad de que aplicar la misma operación dos veces con la misma clave devuelve el valor original: `(x ⊕ k) ⊕ k = x`. Por eso no se necesita una lógica inversa como en César.

![Captura XOR](img/captura_xor.png)

---

## Actividad 3: Manejo de Errores

### Pruebas con César

**1. Carácter no soportado ("ESTÁ ROTO"):**
```scala
procesar_mensaje("ESTÁ ROTO", 4, cesar)
// Resultado: Failure(java.lang.IllegalArgumentException: Carácter no válido: ' ' (solo letras mayúsculas))
```

**2. Clave inválida (k = 180):**
```scala
procesar_mensaje("FUNCIONAL", 180, cesar)
// Resultado: Failure(java.lang.IllegalArgumentException: Clave inválida: 180 (debe ser menor a 100))
```

**3. Mensaje vacío:**
```scala
procesar_mensaje("", 3, cesar)
// Resultado: Success()
```

### Pruebas con XOR

**1. Mensaje con caracteres especiales:**
```scala
procesar_mensaje("hola mundo! c´omo éstas", 5, xor)
// Resultado: Success(mjid%hpkaj$%f±jhj%ìvqdv)
```

**2. Mensaje vacío:**
```scala
procesar_mensaje("", 5, xor)
// Resultado: Success()
```

**Explicación:** XOR no falla con caracteres especiales porque trabaja a nivel de bits sobre el código del carácter, así que `c ^ k` siempre se puede calcular. César, en cambio, depende del alfabeto y por eso necesita validación.

![Captura errores](img/captura_errores.png)

---

## Captura general del código

![Captura del código](img/captura_funcion.png)

---

## Preguntas para Reflexionar

### 1. ¿Por qué el método XOR es su propia función inversa utilizando el mismo operador `^`, mientras que el César requiere invertir el signo de la clave?

XOR tiene la propiedad `(x ⊕ k) ⊕ k = x`. Al aplicar XOR dos veces con la misma clave, los bits se cancelan y se recupera el valor original. César es una suma modular: `(pos + k) mod 26`. Para revertirla hay que restar, lo que equivale a usar `k` negativo.

### 2. ¿Qué ventajas ofrece el uso de `map` sobre un bucle `for` tradicional en este contexto?

- **Inmutabilidad:** `map` no modifica el mensaje original, devuelve una nueva cadena. Un bucle `for` con variables mutables puede causar efectos secundarios.
- **Concisión:** `map` expresa el "qué" (transformar cada carácter) sin el "cómo" (iterar con índice).
- **Composición:** `map` se encadena fácilmente con otras operaciones funcionales (`filter`, `flatMap`).
- **Paralelización:** al ser inmutable, `map` puede ejecutarse en paralelo sin riesgo de corrupción de datos.

### 3. ¿Cómo ayuda el tipado estático a prevenir errores al pasar funciones como argumentos?

La firma `(Char, Int) => Char` obliga a que la lambda recibida:
- Reciba exactamente un `Char` y un `Int` (no se puede pasar una función que reciba `String`)
- Devuelva exactamente un `Char` (no se puede devolver `Int` o `String`)

Si se pasa una lambda con tipo incorrecto, el compilador de Scala rechaza el código **antes de ejecutarlo**, evitando errores en tiempo de ejecución.

---

## Conclusión

Este mini proyecto demuestra el uso de funciones de orden superior en Scala. Al pasar lambdas como parámetros se logra:
- **Flexibilidad:** la misma función `procesar_mensaje` sirve para César y XOR sin modificar su código.
- **Robustez:** el uso de `Try` captura excepciones y evita que el programa colapse.
- **Concisión:** las lambdas expresan la lógica de cifrado en pocas líneas.
