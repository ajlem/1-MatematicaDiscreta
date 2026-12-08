import java.lang.AssertionError;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.function.IntPredicate;
import java.util.function.Predicate;

class Entrega {
  /*
   * Aquí teniu els exercicis del Tema 1 (Lògica).
   *
   * Els mètodes reben de paràmetre l'univers (representat com un array) i els predicats adients
   * (per exemple, `Predicate<Integer> p`). Per avaluar aquest predicat, si `x` és un element de
   * l'univers, podeu fer-ho com `p.test(x)`, que té com resultat un booleà (true si `P(x)` és
   * cert). Els predicats de dues variables són de tipus `BiPredicate<Integer, Integer>` i
   * similarment s'avaluen com `p.test(x, y)`.
   *
   * En cada un d'aquests exercicis us demanam que donat l'univers i els predicats retorneu `true`
   * o `false` segons si la proposició donada és certa (suposau que l'univers és suficientment
   * petit com per poder provar tots els casos que faci falta).
   */
  static class Tema1 {
    /*
     * És cert que ∀x ∃!y. P(x) -> Q(x,y) ?
     */
    static boolean exercici1(int[] universe, Predicate<Integer> p, BiPredicate<Integer, Integer> q) {
        for (int x : universe) {
          boolean trobat = false;
          for (int y : universe) {
              if (p.test(x) && q.test(x, y)) {
                  if (trobat) {
                      // - de 1 valor de y para un mismo x
                      return false;
                  }
                  trobat = true;
              }
          }
          if (!trobat) {
              // Ningún valor de y para algun x
              return false;
          }
    }
    // Si Se cumple la condición para todo x
    return true;
    }

    /*
     * És cert que ∃!x ∀y. P(y) -> Q(x,y) ?
     */
    static boolean exercici2(int[] universe, Predicate<Integer> p, BiPredicate<Integer, Integer> q) {
        int foundX = 0;
        for (int x : universe) {
            boolean validX = true;
            for (int y : universe) {
                if (p.test(y) && !q.test(x, y)) {
                    validX = false;
                    break;
                }
            }
            if (validX) {
                if (foundX == 0) {
                    foundX = x;
                } else {
                    return false; // Existe mas de un x asi que no cumple
                }
            }
        }
        return foundX != 0; // Segun si existe algun x o no que cumpla, ya antes hemos comprobado que fuera solo uno
    }

    /*
     * És cert que ∃x,y ∀z. P(x,z) ⊕ Q(y,z) ?
     */
    static boolean exercici3(int[] universe, BiPredicate<Integer, Integer> p, BiPredicate<Integer, Integer> q) {
        for (int x : universe) {
        for (int y : universe) {
            boolean resultat = true; 
            for (int z : universe) {
                boolean pResultat = p.test(x, z);
                boolean qResultat = q.test(y, z);
                if ((pResultat ^ qResultat) == false) { // XOR
                    resultat = false;
                    break;
                }
            }
            if (resultat) {
                return true;
            }
        }
    }
    return false;
    }

    /*
     * És cert que (∀x. P(x)) -> (∀x. Q(x)) ?
     */
    static boolean exercici4(int[] universe, Predicate<Integer> p, Predicate<Integer> q) {
        boolean pp = true;
        boolean pq = true;
        for (int x : universe) {
            if (!p.test(x)) {
                pp = false;
                break;
            }

        }
        for (int x : universe) {
            if (!q.test(x)) {
                pq = false;
                break;
            }
        }

        if (pp && !pq) {
            return false;
        }
        return true;
    }

    /*
     * Aquí teniu alguns exemples i proves relacionades amb aquests exercicis (vegeu `main`)
     */
    static void tests() {
      // Exercici 1
      // ∀x ∃!y. P(x) -> Q(x,y) ?

      assertThat(
          exercici1(
              new int[] { 2, 3, 5, 6 },
              x -> x != 4,
              (x, y) -> x == y
          )
      );

      assertThat(
          !exercici1(
              new int[] { -2, -1, 0, 1, 2, 3 },
              x -> x != 0,
              (x, y) -> x * y == 1
          )
      );

      // Exercici 2
      // ∃!x ∀y. P(y) -> Q(x,y) ?

      assertThat(
          exercici2(
              new int[] { -1, 1, 2, 3, 4 },
              y -> y <= 0,
              (x, y) -> x == -y
          )
      );

      assertThat(
          !exercici2(
              new int[] { -2, -1, 1, 2, 3, 4 },
              y -> y < 0,
              (x, y) -> x * y == 1
          )
      );

      // Exercici 3
      // ∃x,y ∀z. P(x,z) ⊕ Q(y,z) ?

      assertThat(
          exercici3(
              new int[] { 2, 3, 4, 5, 6, 7, 8 },
              (x, z) -> z % x == 0,
              (y, z) -> z % y == 1
          )
      );

      assertThat(
          !exercici3(
              new int[] { 2, 3 },
              (x, z) -> z % x == 1,
              (y, z) -> z % y == 1
          )
      );

      // Exercici 4
      // (∀x. P(x)) -> (∀x. Q(x)) ?

      assertThat(
          exercici4(
              new int[] { 0, 1, 2, 3, 4, 5, 8, 9, 16 },
              x -> x % 2 == 0, // x és múltiple de 2
              x -> x % 4 == 0 // x és múltiple de 4
          )
      );

      assertThat(
          !exercici4(
              new int[] { 0, 2, 4, 6, 8, 16 },
              x -> x % 2 == 0, // x és múltiple de 2
              x -> x % 4 == 0 // x és múltiple de 4
          )
      );
    }
  }

  /*
   * Aquí teniu els exercicis del Tema 2 (Conjunts).
   *
   * Per senzillesa tractarem els conjunts com arrays (sense elements repetits). Per tant, un
   * conjunt de conjunts d'enters tendrà tipus int[][].
   *
   * Les relacions també les representarem com arrays de dues dimensions, on la segona dimensió
   * només té dos elements. Per exemple
   *   int[][] rel = {{0,0}, {1,1}, {0,1}, {2,2}};
   * i també donarem el conjunt on està definida, per exemple
   *   int[] a = {0,1,2};
   *
   * Les funcions f : A -> B (on A i B son subconjunts dels enters) les representam donant el domini
   * int[] a, el codomini int[] b, i f un objecte de tipus Function<Integer, Integer> que podeu
   * avaluar com f.apply(x) (on x és d'a i el resultat f.apply(x) és de b).
   */
  static class Tema2 {
    /*
     * Comprovau si la relació `rel` definida sobre `a` és d'equivalència.
     *
     * Podeu soposar que `a` està ordenat de menor a major.
     */
    static boolean exercici1(int[] a, int[][] rel) { //Equivalencia = reflex, simetrica y transitiva
       // Comprobamos si es reflexiva
      for (int i = 0; i < a.length; i++) {
          boolean f = false;
          for (int[] p : rel) {
              if (p[0] == a[i] && p[1] == a[i]) {
                  f = true;
                  break;
              }
          }
          if (!f) {
              return false;
          }
      }

      // Revisamos si la relación es simétrica
      for (int[] p : rel) {
          int x = p[0];
          int y = p[1];
          boolean simetrica = false;
          for (int[] simetricaP : rel) {
              if (simetricaP[0] == y && simetricaP[1] == x) {
                  simetrica = true;
                  break;
              }
          }
          if (!simetrica) {
              return false;
          }
      }

      // Revisamos si la relación es transitiva
      for (int[] p1 : rel) {
          int x = p1[0];
          int y = p1[1];
          for (int[] p2 : rel) {
              int z = p2[0];
              int w = p2[1];
              if (y == z) {
                  boolean transitiva = false;
                  for (int[] transitivaP : rel) {
                      if (transitivaP[0] == x && transitivaP[1] == w) {
                          transitiva = true;
                          break;
                      }
                  }
                  if (!transitiva) {
                      return false;
                  }
              }
          }
      }

      return true;
    }

    /*
     * Comprovau si la relació `rel` definida sobre `a` és d'equivalència. Si ho és, retornau el
     * cardinal del conjunt quocient de `a` sobre `rel`. Si no, retornau -1.
     *
     * Podeu soposar que `a` està ordenat de menor a major.
     */
    static int exercici2(int[] a, int[][] rel) {
        if (!exercici1(a, rel)) {
              return -1; // No es una rel de equivalencia
          }

          Set<Integer> visitado = new HashSet<>();
          int cardinal = 0;

          for (int i = 0; i < a.length; i++) {
              int c = a[i];
              if (!visitado.contains(c)) {
                  cardinal++;
                  visitado.add(c);
                  for (int[] p : rel) {
                      if (p[0] == c) {
                          visitado.add(p[1]);
                      }
                  }
              }
          }

          return cardinal;
    }

    /*
     * Comprovau si la relació `rel` definida entre `a` i `b` és una funció.
     *
     * Podeu soposar que `a` i `b` estan ordenats de menor a major.
     */
    static boolean exercici3(int[] a, int[] b, int[][] rel) {
      for (int x : a) {
          boolean imagen = false;
          for (int y : b) {
              if (par(rel, x, y)) {
                  if (imagen) {
                      // Se ha encontrado otra imagen de x, por lo que no es una función
                      return false;
                  }
                  imagen = true;
              }
          }
          if (!imagen) {
                // No se ha encontrado imagen de x, por lo que no es una función
              return false;
          }
      }
      //Se han confirmado todas las condiciones, por lo qeu si es una función
      return true;
    }
    
    //Funcion util y necesaria para exercici3
      static boolean par(int[][] rel, int x, int y) {
          for (int[] p : rel) {
              if (p[0] == x && p[1] == y) {
                  return true;
              }
          }
          return false;
      }

    /*
     * Suposau que `f` és una funció amb domini `dom` i codomini `codom`.  Retornau:
     * - Si és exhaustiva, el màxim cardinal de l'antiimatge de cada element de `codom`.
     * - Si no, si és injectiva, el cardinal de l'imatge de `f` menys el cardinal de `codom`.
     * - En qualsevol altre cas, retornau 0.
     *
     * Podeu suposar que `dom` i `codom` estàn ordenats de menor a major.
     */
    static int exercici4(int[] dom, int[] codom, Function<Integer, Integer> f) {
      if (Esexhaustiva(dom, codom, f)) {
          int amaxcardinal = Encontraramaxcardinal(dom, codom, f);
          return amaxcardinal;
      } else if (Esinyectiva(dom, f)) {
          int Imagencardinal = Encontarimagencardinal(dom, f);
          return Imagencardinal - codom.length;
      } else {
          return 0;
      }
    }
    
    /* AQUI EN ADELANTE VAN VARIAS FUNCIONES UTILES Y NECESARIAS PARA EL EJERCICIO 4*/
    static boolean Esexhaustiva(int[] dom, int[] codom, Function<Integer, Integer> f) {
      for (int y : codom) {
          boolean Tieneimagen = false;
          for (int x : dom) {
              if (f.apply(x) == y) {
                  Tieneimagen = true;
                  break;
              }
          }
          if (!Tieneimagen) {
              return false;
          }
      }
      return true;
  }

  static int Encontraramaxcardinal(int[] dom, int[] codom, Function<Integer, Integer> f) {
      int amaxcardinal = 0;
      for (int y : codom) {
          int cardinal = 0;
          for (int x : dom) {
              if (f.apply(x) == y) {
                  cardinal++;
              }
          }
          amaxcardinal = Math.max(amaxcardinal, cardinal);
      }
      return amaxcardinal;
  }

  static boolean Esinyectiva(int[] dom, Function<Integer, Integer> f) {
      Set<Integer> imagenSet = new HashSet<>();
      for (int x : dom) {
          imagenSet.add(f.apply(x));
      }
      return imagenSet.size() == dom.length;
  }

  static int Encontarimagencardinal(int[] dom, Function<Integer, Integer> f) {
      Set<Integer> imagenSet = new HashSet<>();
      for (int x : dom) {
          imagenSet.add(f.apply(x));
      }
      return imagenSet.size();
  }

    /*
     * Aquí teniu alguns exemples i proves relacionades amb aquests exercicis (vegeu `main`)
     */
    static void tests() {
      // Exercici 1
      // `rel` és d'equivalencia?

      assertThat(
          exercici1(
              new int[] { 0, 1, 2, 3 },
              new int[][] { {0, 0}, {1, 1}, {2, 2}, {3, 3}, {1, 3}, {3, 1} }
          )
      );

      assertThat(
          !exercici1(
              new int[] { 0, 1, 2, 3 },
              new int[][] { {0, 0}, {1, 1}, {2, 2}, {3, 3}, {1, 2}, {1, 3}, {2, 1}, {3, 1} }
          )
      );

      // Exercici 2
      // si `rel` és d'equivalència, quants d'elements té el seu quocient?

      final int[] int09 = { 0, 1, 2, 3, 4, 5, 6, 7, 8 };

      assertThat(
          exercici2(
            int09,
            generateRel(int09, int09, (x, y) -> x % 3 == y % 3)
          )
          == 3
      );

      assertThat(
          exercici2(
              new int[] { 1, 2, 3 },
              new int[][] { {1, 1}, {2, 2} }
          )
          == -1
      );

      // Exercici 3
      // `rel` és una funció?

      final int[] int05 = { 0, 1, 2, 3, 4, 5 };

      assertThat(
          exercici3(
            int05,
            int09,
            generateRel(int05, int09, (x, y) -> x == y)
          )
      );

      assertThat(
          !exercici3(
            int05,
            int09,
            generateRel(int05, int09, (x, y) -> x == y/2)
          )
      );

      // Exercici 4
      // el major |f^-1(y)| de cada y de `codom` si f és exhaustiva
      // sino, |im f| - |codom| si és injectiva
      // sino, 0

      assertThat(
          exercici4(
            int09,
            int05,
            x -> x / 4
          )
          == 0
      );

      assertThat(
          exercici4(
            int05,
            int09,
            x -> x + 3
          )
          == int05.length - int09.length
      );

      assertThat(
          exercici4(
            int05,
            int05,
            x -> (x + 3) % 6
          )
          == 1
      );
    }

    /// Genera un array int[][] amb els elements {a, b} (a de as, b de bs) que satisfàn pred.test(a, b)
    static int[][] generateRel(int[] as, int[] bs, BiPredicate<Integer, Integer> pred) {
      ArrayList<int[]> rel = new ArrayList<>();

      for (int a : as) {
        for (int b : bs) {
          if (pred.test(a, b)) {
            rel.add(new int[] { a, b });
          }
        }
      }

      return rel.toArray(new int[][] {});
    }
  }

  /*
   * Aquí teniu els exercicis del Tema 3 (Grafs).
   *
   * Donarem els grafs en forma de diccionari d'adjacència, és a dir, un graf serà un array
   * on cada element i-èssim serà un array ordenat que contendrà els índexos dels vèrtexos adjacents
   * al i-èssim vèrtex. Per exemple, el graf cicle C_3 vendria donat per
   *
   *  int[][] g = {{1,2}, {0,2}, {0,1}}  (no dirigit: v0 -> {v1, v2}, v1 -> {v0, v2}, v2 -> {v0,v1})
   *  int[][] g = {{1}, {2}, {0}}        (dirigit: v0 -> {v1}, v1 -> {v2}, v2 -> {v0})
   *
   * Podeu suposar que cap dels grafs té llaços.
   */
  static class Tema3 {
    /*
     * Retornau l'ordre menys la mida del graf (no dirigit).
     */
    static int exercici1(int[][] g) {
        int tam = calculateSize(g);
        int orden = calculateOrder(g);
        return orden - tam;
    }
    
    /* FUNCIONES UTILES PARA EJ 1*/
    static int calculateOrder(int[][] grafo) { //orden
        return grafo.length;
    }

    static int calculateSize(int[][] grafo) { //tamaño grafo
        int size = 0;

        for (int i = 0; i < grafo.length; i++) {
            size += grafo[i].length;
        }

        return size / 2; 
    }

    /*
     * Suposau que el graf (no dirigit) és connex. És bipartit?
     */
    static boolean exercici2(int[][] g) {
      return esBipartido(g); 
    }
    
    /* FUNCIONE SPARA EJ 2 */
    public static boolean esBipartido(int[][] g) {
        int n = g.length; // Numero de nodos
        int[] abc = new int[n];
        Arrays.fill(abc, -1);

        // Recorrido desde cada nodo no visitado. 
        for (int i = 0; i < n; i++) {
            if (abc[i] == -1) {
                if (!bipart_h(g, i, abc)) {
                    return false; // No bipartido
                }
            }
        }

        return true; // Bipartido si el recorrido ha ido bien
    }

    private static boolean bipart_h(int[][] grafo, int inicio, int[] c) {
        ArrayList<Integer> fila = new ArrayList<>();
        fila.add(inicio);
        c[inicio] = 0; 

        int f = 0;
        while (f < fila.size()) {
            int actual = fila.get(f++);
            int[] vecinos = grafo[actual];

            for (int vecino : vecinos) {
                if (c[vecino] == -1) {
                    c[vecino] = 1 - c[actual]; 
                    fila.add(vecino);
                } else if (c[vecino] == c[actual]) {
                    return false; 
                }
            }
        }

        return true;
    }

    /*
     * Suposau que el graf és un DAG. Retornau el nombre de descendents amb grau de sortida 0 del
     * vèrtex i-èssim.
     */
    static int exercici3(int[][] g, int i) {
        return -1; //TO DO
    }

    /*
     * Donat un arbre arrelat (dirigit, suposau que l'arrel es el vèrtex 0), trobau-ne el diàmetre
     * del graf subjacent. Suposau que totes les arestes tenen pes 1.
     */
    static int exercici4(int[][] g) {
      return -1; //TO DO
    }

    /*
     * Aquí teniu alguns exemples i proves relacionades amb aquests exercicis (vegeu `main`)
     */
    static void tests() {
      final int[][] undirectedK6 = {
        { 1, 2, 3, 4, 5 },
        { 0, 2, 3, 4, 5 },
        { 0, 1, 3, 4, 5 },
        { 0, 1, 2, 4, 5 },
        { 0, 1, 2, 3, 5 },
        { 0, 1, 2, 3, 4 },
      };

      /*
         1
      4  0  2
         3
      */
      final int[][] undirectedW4 = {
        { 1, 2, 3, 4 },
        { 0, 2, 4 },
        { 0, 1, 3 },
        { 0, 2, 4 },
        { 0, 1, 3 },
      };

      // 0, 1, 2 | 3, 4
      final int[][] undirectedK23 = {
        { 3, 4 },
        { 3, 4 },
        { 3, 4 },
        { 0, 1, 2 },
        { 0, 1, 2 },
      };

      /*
             7
             0
           1   2
             3   8
             4
           5   6
      */
      final int[][] directedG1 = {
        { 1, 2 }, // 0
        { 3 },    // 1
        { 3, 8 }, // 2
        { 4 },    // 3
        { 5, 6 }, // 4
        {},       // 5
        {},       // 6
        { 0 },    // 7
        {},
      };


      /*
              0
         1    2     3
            4   5   6
           7 8
      */

      final int[][] directedRTree1 = {
        { 1, 2, 3 }, // 0 = r
        {},          // 1
        { 4, 5 },    // 2
        { 6 },       // 3
        { 7, 8 },    // 4
        {},          // 5
        {},          // 6
        {},          // 7
        {},          // 8
      };

      /*
            0
            1
         2     3
             4   5
                6  7
      */

      final int[][] directedRTree2 = {
        { 1 },
        { 2, 3 },
        {},
        { 4, 5 },
        {},
        { 6, 7 },
        {},
        {},
      };

      assertThat(exercici1(undirectedK6) == 6 - 5*6/2);
      assertThat(exercici1(undirectedW4) == 5 - 2*4);

      assertThat(exercici2(undirectedK23));
      assertThat(!exercici2(undirectedK6));

      assertThat(exercici3(directedG1, 0) == 3);
      assertThat(exercici3(directedRTree1, 2) == 3);

      assertThat(exercici4(directedRTree1) == 5);
      assertThat(exercici4(directedRTree2) == 4);
    }
  }

  /*
   * Aquí teniu els exercicis del Tema 4 (Aritmètica).
   *
   * Per calcular residus podeu utilitzar l'operador %, però anau alerta amb els signes.
   * Podeu suposar que cada vegada que se menciona un mòdul, és major que 1.
   */
  static class Tema4 {
    /*
     * Donau la solució de l'equació
     *
     *   ax ≡ b (mod n),
     *
     * Els paràmetres `a` i `b` poden ser negatius (`b` pot ser zero), però podeu suposar que n > 1.
     *
     * Si la solució és x ≡ c (mod m), retornau `new int[] { c, m }`, amb 0 ⩽ c < m.
     * Si no en té, retornau null.
     */
    static int[] exercici1(int a, int b, int n) {
        // por si a y b negativos
        a = (a % n + n) % n;
        b = (b % n + n) % n;

        // Comprobar si la ecuación tiene solución
        int gcd = gcd(a, n);
        if (b % gcd != 0) {
            return null; // No existe solución
        }

        // Calcular los valores para c y m
        int c = (euclidesExtendido(a / gcd, n / gcd) * (b / gcd)) % (n / gcd);
        if (c < 0) {
            c += n / gcd; // Asegurarse de que c sea positivo
        }

        return new int[]{c, n / gcd};
    }

    private static int gcd(int a, int b) {
        if (b == 0) {
            return a;
        }
        return gcd(b, a % b);
    }

    private static int euclidesExtendido(int a, int b) {
        int[] prev = {a, 1, 0};
        int[] curr = {b, 0, 1};
        while (curr[0] != 0) {
            int quotient = prev[0] / curr[0];
            int[] temp = Arrays.copyOf(prev, 3);
            prev[0] = curr[0];
            prev[1] = curr[1];
            prev[2] = curr[2];
            curr[0] = temp[0] - quotient * curr[0];
            curr[1] = temp[1] - quotient * curr[1];
            curr[2] = temp[2] - quotient * curr[2];
        }
        return prev[1];
    }

    /*
     * Donau la solució (totes) del sistema d'equacions
     *
     *  { x ≡ b[0] (mod n[0])
     *  { x ≡ b[1] (mod n[1])
     *  { x ≡ b[2] (mod n[2])
     *  { ...
     *
     * Cada b[i] pot ser negatiu o zero, però podeu suposar que n[i] > 1. També podeu suposar
     * que els dos arrays tenen la mateixa longitud.
     *
     * Si la solució és de la forma x ≡ c (mod m), retornau `new int[] { c, m }`, amb 0 ⩽ c < m.
     * Si no en té, retornau null.
     */
    static int[] exercici2a(int[] b, int[] n) {
        int length = b.length;

        // Encara que poguem suposar que tenen mateixa longitud comprovam igual :)
        if (length == 0 || n.length != length) {
            return null;
        }

        int c = b[0]; // Residuo inicial
        int m = n[0]; // mod inicial

        // Iterar
        for (int i = 1; i < length; i++) {
            int a = m; // Coeficiente para el mod actual
            int bValue = (b[i] % n[i] + n[i]) % n[i]; // Residuo positivo en este ciclo del bucle
            int nValue = n[i]; // Mod actual

            // Resolver la congruencia c * a ≡ bValue (mod nValue)
            int[] solution = exercici1(a, bValue - c, nValue);
            if (solution == null) {
                return null; // No existe solución
            }

            // Actualizar c y m para el prox ciclo del bucle
            c = (c + (m * solution[0])) % (m * solution[1]);
            m *= solution[1];
        }

        // Asegurarse de que c sea positivo
        if (c < 0) {
            c += m;
        }

        return new int[]{c, m};
    }

    /*
     * Donau la solució (totes) del sistema d'equacions
     *
     *  { a[0]·x ≡ b[0] (mod n[0])
     *  { a[1]·x ≡ b[1] (mod n[1])
     *  { a[2]·x ≡ b[2] (mod n[2])
     *  { ...
     *
     * Cada a[i] o b[i] pot ser negatiu (b[i] pot ser zero), però podeu suposar que n[i] > 1. També
     * podeu suposar que els tres arrays tenen la mateixa longitud.
     *
     * Si la solució és de la forma x ≡ c (mod m), retornau `new int[] { c, m }`, amb 0 ⩽ c < m.
     * Si no en té, retornau null.
     */
    static int[] exercici2b(int[] a, int[] b, int[] n) {
        int[] x = {0, 1}; //Inic
        int[] result;

        for (int i = 0; i < a.length; i++) {
            result = exercici1(a[i], b[i], n[i]);
            if (result == null) {
                return null; // No existe solución
            }

            int c1 = x[0];
            int m1 = x[1];
            int c2 = result[0];
            int m2 = result[1];

            // Teorema xines
            int gcd = gcd(m1, m2);
            if ((c2 - c1) % gcd != 0) {
                return null; // null, no hay solución!
            }

            int lcm = m1 * (m2 / gcd); // mcm (min comun multiplo)

            int c = (c1 + (c2 - c1) * (m1 / gcd) * euclidesExtendido(m1 / gcd, m2 / gcd)) % lcm;
            if (c < 0) {
                c += lcm; // Para asegurarnos de que c sea positivo
            }

            x[0] = c;
            x[1] = lcm;
        }

        return x;
    }

    /*
     * Suposau que n > 1. Donau-ne la seva descomposició en nombres primers, ordenada de menor a
     * major, on cada primer apareix tantes vegades com el seu ordre. Per exemple,
     *
     * exercici4a(300) --> new int[] { 2, 2, 3, 5, 5 }
     *
     * No fa falta que cerqueu algorismes avançats de factorització, podeu utilitzar la força bruta
     * (el que coneixeu com el mètode manual d'anar provant).
     */
    static ArrayList<Integer> exercici3a(int n) {
        ArrayList<Integer> primers = new ArrayList<>();

        for (int i = 2; i <= n; i++) {
            while (n % i == 0) {
                primers.add(i);
                n /= i;
            }
        }

        return primers;
    }

    /*
     * Retornau el nombre d'elements invertibles a Z mòdul n³.
     *
     * Alerta: podeu suposar que el resultat hi cap a un int (32 bits a Java), però n³ no té perquè.
     * De fet, no doneu per suposat que pogueu tractar res més gran que el resultat.
     *
     * No podeu utilitzar `long` per solucionar aquest problema. Necessitareu l'exercici 3a.
     * No, tampoc podeu utilitzar `double`.
     */
    static int exercici3b(int n) {
        int phi1 = calcularPhi(n); //Primero hacemos phi para n

        int phie3 = phi1 * n * n; //Luego lo hacemos todo para n^3
        return phie3;
    }
    
    /* calcular phi para el ej 3b */
    private static int calcularPhi(int n) {
        ArrayList<Integer> primos = exercici3a(n);

        int resultado = 1;
        int primerActual = primos.get(0);
        int contador = 1;
        for (int i = 1; i < primos.size(); i++) {
            if (primos.get(i) == primerActual) {
                contador++;
            } else {
                resultado *= (Math.pow(primerActual, contador - 1) * (primerActual - 1));
                primerActual = primos.get(i);
                contador = 1;
            }
        }
        resultado *= (Math.pow(primerActual, contador - 1) * (primerActual - 1));
        return resultado;
    }

    /*
     * Aquí teniu alguns exemples i proves relacionades amb aquests exercicis (vegeu `main`)
     */
    static void tests() {
      assertThat(Arrays.equals(exercici1(17, 1, 30), new int[] { 23, 30 }));
      assertThat(Arrays.equals(exercici1(-2, -4, 6), new int[] { 2, 3 }));
      assertThat(exercici1(2, 3, 6) == null);

      assertThat(
        exercici2a(
          new int[] { 1, 0 },
          new int[] { 2, 4 }
        )
        == null
      );

      assertThat(
        Arrays.equals(
          exercici2a(
            new int[] { 3, -1, 2 },
            new int[] { 5,  8, 9 }
          ),
          new int[] { 263, 360 }
        )
      );

      assertThat(
        exercici2b(
          new int[] { 1, 1 },
          new int[] { 1, 0 },
          new int[] { 2, 4 }
        )
        == null
      );

      assertThat(
        Arrays.equals(
          exercici2b(
            new int[] { 2,  -1, 5 },
            new int[] { 6,   1, 1 },
            new int[] { 10,  8, 9 }
          ),
          new int[] { 263, 360 }
        )
      );

      assertThat(exercici3a(10).equals(List.of(2, 5)));
      assertThat(exercici3a(1291).equals(List.of(1291)));
      assertThat(exercici3a(1292).equals(List.of(2, 2, 17, 19 )));

      assertThat(exercici3b(10) == 400);

      // Aquí 1292³ ocupa més de 32 bits amb el signe, però es pot resoldre sense calcular n³.
      assertThat(exercici3b(1292) == 961_496_064);

      // Aquest exemple té el resultat fora de rang
      //assertThat(exercici3b(1291) == 2_150_018_490);
    }
  }

  /*
   * Aquest mètode `main` conté alguns exemples de paràmetres i dels resultats que haurien de donar
   * els exercicis. Podeu utilitzar-los de guia i també en podeu afegir d'altres (no els tendrem en
   * compte, però és molt recomanable).
   *
   * Podeu aprofitar el mètode `assertThat` per comprovar fàcilment que un valor sigui `true`.
   */
  public static void main(String[] args) {
    Tema1.tests();
    Tema2.tests();
    Tema3.tests();
    Tema4.tests();
  }

  /// Si b és cert, no fa res. Si b és fals, llança una excepció (AssertionError).
  static void assertThat(boolean b) {
    if (!b)
      throw new AssertionError();
  }
}

// vim: set textwidth=100 shiftwidth=2 expandtab :
