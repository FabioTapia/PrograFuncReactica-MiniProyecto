import scala.util.Try

def procesar_mensaje(mensaje: String, clave: Int, cifrar: (Char, Int) => Char): Try[String] = {
  Try(mensaje.map(c=> cifrar(c, clave)))
}

//LAMBDA CESAR (metodo cesar) DE AQUI EL Ejemplo 1 y el 2 (de lo de abajo del 3)
val cesar: (Char, Int) => Char = (c, k) => {
  if (!c.isUpper) throw new IllegalArgumentException(s"Carácter no válido: '$c' (solo letras mayúsculas)")
  if (k > 100) throw new IllegalArgumentException(s"Clave inválida: $k (debe ser menor a 100)")
  ('A' + (c - 'A' + k) % 26).toChar
}

//LAMBDA XOR (metodo XOR)
val xor: (Char, Int) => Char = (c, k) => (c ^ k).toChar

//2.) Pruebas de Cifradoi y Descifrado

//2.1) Caso Cesar

procesar_mensaje("FUNCIONAL", 3, cesar) //CIFRAR FUNCIONAL
procesar_mensaje("IXQFLRQDO", -3, cesar) //DESCIFRAR EL RESULTADO CON -3

//2.2 Caso XOR

procesar_mensaje("scala", 5, xor) //CIFRAR LA PALABRA SCALA
procesar_mensaje("vfdid", 5, xor) //DESCIFRAR CON EL MISMO DATO

//3.) Manejo de Errores

// Con cesar
procesar_mensaje("ESTÁ ROTO", 4, cesar) //caracter ni soportado
procesar_mensaje("FUNCIONAL", 180, cesar) // clave invalida
procesar_mensaje("", 3, cesar) //mensaje vacio

//Con XOR
procesar_mensaje("hola mundo! c´omo éstas", 5, xor)
procesar_mensaje("", 5, xor)

