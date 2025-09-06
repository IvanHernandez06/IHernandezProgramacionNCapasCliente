package com.digis.IHernandezProgramacionNCapas.Controller;

import com.digis.IHernandezProgramacionNCapas.ML.Direccion;
import com.digis.IHernandezProgramacionNCapas.ML.Result;
import com.digis.IHernandezProgramacionNCapas.ML.Usuarios;
import com.digis.IHernandezProgramacionNCapas.ML.RolML;
import com.digis.IHernandezProgramacionNCapas.ML.Pais;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

@Controller
@RequestMapping("Usuario")
public class UsuarioController {

    @GetMapping
    public String Index(Model model) {

        RestTemplate restTemplate = new RestTemplate();
        ResponseEntity<Result<List<Usuarios>>> responseEntity = restTemplate.exchange("http://localhost:8080/usuarioApi",
                HttpMethod.GET,
                HttpEntity.EMPTY,
                new ParameterizedTypeReference<Result<List<Usuarios>>>() {
        });
        if (responseEntity.getStatusCode() == HttpStatusCode.valueOf(200)) {
            model.addAttribute("usuarioBusqueda", new Usuarios());

            Result result = responseEntity.getBody();

            if (result.correct) {
                model.addAttribute("usuarios", result.object);

            } else {
                model.addAttribute("usuarios", null);
            }
        }
        return "UsuarioIndex";
    }

    @GetMapping("/action/{idUsuario}")
    public String add(@PathVariable("idUsuario") int idUsuario, Model model) {

        if (idUsuario == 0) {

            RestTemplate restTemplate = new RestTemplate();
            ResponseEntity<Result<RolML>> responseRoles = restTemplate.exchange(
                    "http://localhost:8080/rolApi",
                    HttpMethod.GET,
                    HttpEntity.EMPTY,
                    new ParameterizedTypeReference<Result<RolML>>() {
            }
            );
            if (responseRoles.getStatusCode() == HttpStatusCode.valueOf(200)) {
                model.addAttribute("usuarioBusqueda", new Usuarios());
                Result result = responseRoles.getBody();

                if (result.correct) {
                    model.addAttribute("Roles", result.objects);

                } else {
                    model.addAttribute("Roles", null);
                }
            }

            ResponseEntity<Result<Pais>> responsePaies = restTemplate.exchange(
                    "http://localhost:8080/paisApi",
                    HttpMethod.GET,
                    HttpEntity.EMPTY,
                    new ParameterizedTypeReference<Result<Pais>>() {
            }
            );

            if (responsePaies.getStatusCode() == HttpStatusCode.valueOf(200)) {
                model.addAttribute("usuarioBusqueda", new Usuarios());
                Result result = responsePaies.getBody();

                if (result.correct) {
                    model.addAttribute("Paises", result.objects);

                } else {
                    model.addAttribute("Paises", null);
                }
            }

            model.addAttribute("Usuario", new Usuarios());
            return "usuarioForm";

        } else {
            RestTemplate restTemplate = new RestTemplate();
            ResponseEntity<Result<Usuarios>> responseEntity = 
                    restTemplate.exchange("http://localhost:8080/usuarioApi/" + idUsuario,
                    HttpMethod.GET,
                    HttpEntity.EMPTY,
                    new ParameterizedTypeReference<Result<Usuarios>>() {
            });

            if (responseEntity.getStatusCode() == HttpStatusCode.valueOf(200)) {

                Result result = responseEntity.getBody();

                if (result.correct) {
                    model.addAttribute("usuario", result.object);

                } else {
                    model.addAttribute("usuario", null);
                }
            }
            return "usuarioDetail";
        }
    }

    @GetMapping("formEditable")
    public String formEditable(
            @RequestParam int idUsuario,
            @RequestParam(required = false) Integer idDireccion,
            @ModelAttribute("usuario") Usuarios usuario,
            Model model) {
        
        RestTemplate restTemplate = new RestTemplate();
        if (idDireccion == null) {
//            Editar Usuario\

        } else if (idDireccion == 0) {
//            Agregar nueva dirección a usuario existente

        } else {
//            Editar dirección existente
            ResponseEntity<Result<Direccion>> responseEntity
                    = restTemplate.exchange("http://localhost:8080/usuarioApi/"+ idUsuario,
                            
                            HttpMethod.GET,
                            HttpEntity.EMPTY,
                            new ParameterizedTypeReference<Result<Direccion>>() {
                    });
            if (responseEntity.getStatusCode() == HttpStatusCode.valueOf(200)) {
                Result result = responseEntity.getBody();
                Direccion direccion = (Direccion) result.object;
                usuario.Direccion = new ArrayList<>();
                usuario.setIdUsuario(idUsuario);
                usuario.Direccion.add((direccion));
                model.addAttribute("usuario", result.correct ? usuario : null);
            }
            
            return "usuarioForm";

        }

        return "usuarioForm";

    }

    @GetMapping("/Form")
    public String Form(
            @RequestParam(name = "IdUsuario", required = false, defaultValue = "0") int IdUsuario,
            @RequestParam(name = "IdDireccion", required = false, defaultValue = "0") int IdDireccion,
            @ModelAttribute("usuario") Usuarios usuario,
            Model model) {

        RestTemplate restTemplate = new RestTemplate();
        if (IdUsuario == 0 && IdDireccion == 0) {
            //Agregar Usuario
            return "Form";
        } else if (IdUsuario != 0 && IdDireccion == -1) {
            ResponseEntity<Result<Usuarios>> responseEntity = restTemplate.exchange(url + "usuario" + "/" + IdUsuario,
                    HttpMethod.GET,
                    HttpEntity.EMPTY,
                    new ParameterizedTypeReference<Result<Usuarios>>() {
            });
            if (responseEntity.getStatusCode() == HttpStatusCode.valueOf(200)) {
                Result result = responseEntity.getBody();
                usuario = (Usuarios) result.object;
                usuario.setIdUsuario(IdUsuario);

                usuario.Direccion = new ArrayList<>();
                Direccion direccion = new Direccion();
                direccion.setIdDireccion(IdDireccion);
                usuario.Direccion.add((direccion));
                model.addAttribute("usuario", result.correct ? usuario : null);
            }
            //Editar Usuario
            return "Form";
        } else if (IdUsuario != 0 && IdDireccion == 0) {
            usuario.setIdUsuario(IdUsuario);
            //Agregar Dirección
            return "Form";
        } else if (IdUsuario != 0 && IdDireccion != 0 && IdDireccion != -1) {
            //Editar Dirección
            ResponseEntity<Result<Direccion>> responseEntity
                    = restTemplate.exchange(url + "direccion" + "/" + IdDireccion,
                            HttpMethod.GET,
                            HttpEntity.EMPTY,
                            new ParameterizedTypeReference<Result<Direccion>>() {
                    });
            if (responseEntity.getStatusCode() == HttpStatusCode.valueOf(200)) {
                Result result = responseEntity.getBody();
                Direccion direccion = (Direccion) result.object;
                usuario.Direccion = new ArrayList<>();
                usuario.setIdUsuario(IdUsuario);
                usuario.Direccion.add((direccion));
                model.addAttribute("usuario", result.correct ? usuario : null);
            }
            return "Form";
        }
        return "error";
    }

//    
//    
//    @PostMapping("/add")
//    public String Add(@RequestParam("imagenFile") MultipartFile imagen,
//            @ModelAttribute("usuario") Usuarios usuario
//    ) {
//        RestTemplate restTemplate = new RestTemplate();
//
//        if (imagen != null && !imagen.isEmpty()) {
//            try {
//                String nombreArchivo = imagen.getOriginalFilename();
//                if (nombreArchivo != null) {
//                    String extension = nombreArchivo.substring(nombreArchivo.lastIndexOf('.') + 1).toLowerCase();
//                    if (extension.matches("jpg|jpeg|png")) {
//                        String base64Img = Base64.getEncoder().encodeToString(imagen.getBytes());
//                        usuario.setImagen(base64Img);
//                    }
//                }
//            } catch (Exception ex) {
//
//            }
//        }
//        int idUsuario = usuario.getIdUsuario();
//        int idDireccion = usuario.Direccion.get(0).getIdDireccion();
//        if (idUsuario == 0 && idDireccion == 0) {
//            HttpHeaders headers = new HttpHeaders();
//            headers.setContentType(MediaType.APPLICATION_JSON);
//
//            HttpEntity<Usuarios> requestEntity = new HttpEntity<>(usuario, headers);
//            ResponseEntity<Result<Usuarios>> responseEntity
//                    = restTemplate.exchange(url + "usuario",
//                            HttpMethod.POST,
//                            requestEntity,
//                            new ParameterizedTypeReference<Result<Usuarios>>() {
//                    });
//            if (responseEntity.getStatusCode() == HttpStatusCode.valueOf(200)) {
//                Result result = responseEntity.getBody();
//                if (result.correct) {
//                    return "redirect:/usuario";
//                }
//            }
//        } else if (idUsuario != 0 && idDireccion == -1) {
//            HttpHeaders headers = new HttpHeaders();
//            headers.setContentType(MediaType.APPLICATION_JSON);
//
//            HttpEntity<Usuarios> requestEntity = new HttpEntity<>(usuario, headers);
//            ResponseEntity<Result<Usuarios>> responseEntity
//                    = restTemplate.exchange(url + "usuario" + "/" + idUsuario,
//                            HttpMethod.PUT,
//                            requestEntity,
//                            new ParameterizedTypeReference<Result<Usuarios>>() {
//                    });
//            if (responseEntity.getStatusCode() == HttpStatusCode.valueOf(200)) {
//                Result result = responseEntity.getBody();
//                if (result.correct) {
//                    return "redirect:/usuario";
//                }
//            }
//
//        } else if (idUsuario != 0 && idDireccion == 0) {
//            HttpHeaders headers = new HttpHeaders();
//            headers.setContentType(MediaType.APPLICATION_JSON);
//            HttpEntity<Usuarios> requestEntity = new HttpEntity<>(usuario, headers);
//            ResponseEntity<Result<Usuarios>> responseEntity
//                    = restTemplate.exchange(url + " direccion",
//                            HttpMethod.POST,
//                            requestEntity,
//                            new ParameterizedTypeReference<Result<Usuarios>>() {
//                    });
//            if (responseEntity.getStatusCode() == HttpStatusCode.valueOf(200)) {
//                Result result = responseEntity.getBody();
//                if (result.correct) {
//                    return "redirect:/usuario/Detalles/" + idUsuario;
//                }
//
//            }
//        } else if (idUsuario != 0 && idDireccion != 0 && idDireccion != -1) {
//            HttpHeaders headers = new HttpHeaders();
//            headers.setContentType(MediaType.APPLICATION_JSON);
//            HttpEntity<Usuarios> requestEntity = new HttpEntity<>(usuario, headers);
//            ResponseEntity<Result<Usuarios>> responseEntity
//                    = restTemplate.exchange(url + " direccion/" + idDireccion,
//                            HttpMethod.PUT,
//                            requestEntity,
//                            new ParameterizedTypeReference<Result<Usuarios>>() {
//                    });
//            if (responseEntity.getStatusCode() == HttpStatusCode.valueOf(200)) {
//                Result result = responseEntity.getBody();
//                if (result.correct) {
//                    return "redirect:/usuario/Detalles/" + idUsuario;
//                }
//
//            }
//        }
//
//        return "Error";
//    }
//
//    @GetMapping("/deleteUser/{idUsuario}")
//    public String Delete(@PathVariable("idUsuario") int idUsuario, Model model) {
//
//        RestTemplate restTemplate = new RestTemplate();
//        ResponseEntity<Result<Usuarios>> responseEntity = restTemplate.exchange(
//                "http://localhost:8080/usuarioApi/Delete/{idUsuario}",
//                HttpMethod.GET,
//                HttpEntity.EMPTY,
//                new ParameterizedTypeReference<Result<Usuarios>>() {
//        },
//                idUsuario
//        );
//
//        if (responseEntity.getStatusCode() == HttpStatusCode.valueOf(200)) {
//
//            Result result = responseEntity.getBody();
//
//            if (result.correct) {
//                model.addAttribute("usuarios", result.object);
//
//            } else {
//                model.addAttribute("usuarios", null);
//            }
//        }
//        return "redirect:/Usuario";
//    }
//    @GetMapping("/cambiarEstado/{IdUsuario}")
//    @ResponseBody
//    public Result cambiarEstado(@PathVariable int IdUsuario) {
//
//        return usuarioJPADAOImplementation.BajaLogica(IdUsuario);
//    }
//    @PostMapping
//    public String Index(Model model, @ModelAttribute("usuarioBusqueda") Usuarios usuarioBusqueda) {
//
//        Result result = usuarioDAOImplementation.GetAll(usuarioBusqueda);
//        //model.addAttribute("alumnoBusqueda", alumnoBusqueda);
//        model.addAttribute("usuarios", result.objects);
//        return "UsuarioIndex";
//
//    }
//
//
//    @GetMapping("formEditable")
//    public String formEditable(
//            @RequestParam int idUsuario,
//            @RequestParam(required = false) Integer idDireccion,
//            Model model) {
//
//        if (idDireccion == null) {
////            Editar Usuario\
////            Usuarios usuario = new Usuarios();
////            usuario.setIdUsuario(idUsuario);
////            usuario.setDireccion(new ArrayList<>());
////            Direccion direccion = new Direccion();
////            direccion.setIdDireccion(-1);
////            usuario.getDireccion().add(direccion);
////
////            model.addAttribute("Usuario", usuario);
//
////            Result result = usuarioDAOImplementation.GetId(idUsuario);
//            Result result = usuarioJPADAOImplementation.GetOne(idUsuario);
//
//            Usuarios usuarioML = (Usuarios) result.object;
////            usuarioML.setSexo(usuarioML.getSexo().trim());
//            usuarioML.Direccion = new ArrayList<>();
//            Direccion dir = new Direccion();
//            dir.setIdDireccion(-1);
//            usuarioML.Direccion = new ArrayList<>();
//            usuarioML.Direccion.add(dir);
//
//            if (result.correct) {
//                model.addAttribute("Usuario", result.object);
//                // model.addAttribute("roles", rolDAOImplementation.GetAll().objects);
//                model.addAttribute("Roles", rolJPADAOImplementation.GetAll().objects);
//
//            } else {
//                model.addAttribute("Usuario", null);
//            }
//
//        } else if (idDireccion == 0) {
////            Agregar nueva dirección a usuario existente
//            Result result = usuarioDAOImplementation.GetId(idUsuario);
//
//            if (result.correct) {
//                model.addAttribute("Usuario", result.object);
//            } else {
//                model.addAttribute("Usuario", null);
//            }
//            Usuarios usuario = new Usuarios();
//            usuario.setIdUsuario(idUsuario);
//            usuario.Direccion = new ArrayList<>();
//            usuario.Direccion.add(new Direccion());
//
//            model.addAttribute("Usuario", usuario);
//
////            Usuarios usuario = new Usuarios();
////            usuario.setIdUsuario(idUsuario);
////            usuario.setDireccion(new ArrayList<>());
////            Direccion direccion = new Direccion();
////
////            model.addAttribute("Usuario", usuario);
//        } else {
////            Editar dirección existente
//
//            Result result = direccionDAOImplentation.GetId(idDireccion);
//
//            if (result.correct) {
//
//                Usuarios usuario = new Usuarios();
//                usuario.setIdUsuario(idUsuario);
//                usuario.setDireccion(new ArrayList<>());
//                usuario.getDireccion().add((Direccion) result.object);
//
//                //Result resultEstados = estadoDAOImplementation.EstadoByIdPais(usuario.Direcciones.get(0).Colonia.Municipio.Estado.Pais.getIdPais());
//                model.addAttribute("Usuario", usuario);
//
//                model.addAttribute("paises", paisDAOImplementation.GetAll().objects);
//                model.addAttribute("estados", estadoDAOImplementation.GetAll(usuario.Direccion.get(0).Colonia.Municipio.Estado.Pais.getIdPais()).objects);
//                model.addAttribute("municipios", municipioDAOImplementation.GetAll(usuario.Direccion.get(0).Colonia.Municipio.Estado.getIdEstado()).objects);
//                model.addAttribute("colonias", coloniaDAOImplementation.GetAll(usuario.Direccion.get(0).Colonia.Municipio.getIdMunicipio()).objects);
//
//            } else {
//                model.addAttribute("Usuario", null);
//            }
//
//        }
//        //model.addAttribute("Roles", rolDAOImplementation.GetAll().objects);
//        model.addAttribute("Roles", rolJPADAOImplementation.GetAll().objects);
//
//        model.addAttribute("Paises", paisJPADAOImplementation.GetAll().objects);
//        return "usuarioForm";
//
//    }
//
//    @PostMapping("usuarioForm") // localhost:8081/alumno/add
//    public String Add(@ModelAttribute Usuarios usuario,
//            Model model,
//            @RequestParam(name = "imagenFile", required = false) MultipartFile imagen,
//            RedirectAttributes redirectAttributes) {
//
//        if (usuario.getIdUsuario() == 0) {
//
//            if (imagen != null && !imagen.isEmpty()) {
//                String nombre = imagen.getOriginalFilename();
//
//                String extension = nombre.split("\\.")[1];
//                if (extension.equals("jpg")) {
//                    try {
//                        byte[] bytes = imagen.getBytes();
//
//                        String base64Image = Base64.getEncoder().encodeToString(bytes);
//
//                        usuario.setImagen(base64Image);
//                    } catch (Exception ex) {
//
//                        System.out.println("Error");
//                    }
//                }
//            }
//            Result result = usuarioJPADAOImplementation.Add(usuario);
//            return "redirect:/Usuario";
//        }
//
//        if (usuario.getIdUsuario() > 0) {
//            if (usuario.Direccion.get(0).getIdDireccion() == -1) { //Editar usuario
//
//                model.addAttribute("Usuario", usuario);
//
//                //Volver a pintar la lista de roles
//                //model.addAttribute("roles", rolDAOImplementation.GetAll().objects);
//                model.addAttribute("Roles", rolJPADAOImplementation.GetAll().objects);
//
//                if (imagen != null && !imagen.isEmpty()) {
//                    String nombre = imagen.getOriginalFilename();
//                    //archivo.jpg
//                    //[archivo,jpg]
//                    String extension = nombre.split("\\.")[1];
//                    if (extension.equals("jpg")) {
//                        try {
//                            byte[] bytes = imagen.getBytes();
//                            String base64Image = Base64.getEncoder().encodeToString(bytes);
//                            usuario.setImagen(base64Image);
//                        } catch (Exception ex) {
//                            System.out.println("Error");
//                        }
//
//                    }
//                }
//
//                //Autoinferencia
//                //Result result = usuarioDAOImplementation.EditarUsuario(usuario);
//                Result result = usuarioJPADAOImplementation.Update(usuario);
//                return "redirect:/Usuario";
//                //}
//
//            } else if (usuario.Direccion.get(0).getIdDireccion() == 0) { //Agregar direccion
//                //Si bindingResult tiene errores...
//                //if (bindingResult.hasErrors()) {
//                model.addAttribute("Usuario", usuario);
//
//                //return "UsuarioForm";
//                //} else {
//                //Autoinferencia
//                Result result = direccionDAOImplentation.AgregarDireccion(usuario);
//                return "redirect:/Usuario";
//
////                usuario.Direcciones.get(0).IdUsuario = usuario.getIdUsuario();
////                Result result = direccionJPADAOImplementation.Add(usuario);
//                //}
//            } else { //Editar direccion
//
//                //Autoinferencia                
//                Result result = direccionDAOImplentation.EditarDireccion(usuario);
//                return "redirect:/Usuario";
//
//                //usuario.Direcciones.get(0).IdUsuario = usuario.getIdUsuario();
////                Result result = direccionJPADAOImplementation.Update(usuario);
//            }
//        }
//
//        return "redirect:/Usuario";
//    }
//
//    @GetMapping("deleteDireccion/{IdDireccion}/{IdUsuario}")
//    public String Delete(Model model,
//            @PathVariable("IdUsuario") int IdUsuario,
//            @PathVariable("IdDireccion") int IdDireccion) {
//
//        // Lógica para eliminar la dirección
////        Result result = direccionDAOImplentation.EliminarDireccion(IdDireccion);
//        Result result = direccionJPADAOImplementation.Delete(IdDireccion);
//
//        return "redirect:/Usuario/action/" + IdUsuario;
//    }
//
//    @GetMapping("deleteUser/{IdUsuario}")
//    public String Delete(@PathVariable("IdUsuario") int IdUsuario) {
//
////      Result result =usuarioDAOImplementation.Delete(IdUsuario);s
//        Result result = usuarioJPADAOImplementation.Delete(IdUsuario);
//
//        return "redirect:/Usuario";
//    }
//
//    @RequestMapping("getDireccionById")
//    @ResponseBody
//    public Result mostrarDireccion(@RequestParam("idDireccion") int IdDireccion, Model model) {
//        return direccionDAOImplentation.GetId(IdDireccion);
////        return direccionJPADAOImplementation.GetById(IdDireccion);
//    }
//
//
//    @GetMapping("cargamasiva")
//    public String CargaMasiva() {
//        return "CargaMasiva";
//    }
//
//    @PostMapping("cargamasiva")
//    public String CargaMasiva(@RequestParam("archivo") MultipartFile file,
//            Model model,
//            HttpSession session) {
//
//        String root = System.getProperty("user.dir");
//        String rutaArchivo = "/src/main/resources/archivos/";
//        String fechaSubida = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmSS"));
//        String rutaFinal = root + rutaArchivo + fechaSubida + file.getOriginalFilename();
//
//        try {
//            file.transferTo(new File(rutaFinal));
//        } catch (Exception ex) {
//            System.out.println(ex.getLocalizedMessage());
//        }
//
//        if (file.getOriginalFilename().split("\\.")[1].equals("txt")) {
//            List<Usuarios> usuarios = ProcesarTXT(new File(rutaFinal));
//            List<ErrorCM> errores = ValidarDatos(usuarios);
//
//            if (errores.isEmpty()) {
//                model.addAttribute("listaErrores", errores);
//                model.addAttribute("archivoCorrecto", true);
//                session.setAttribute("path", rutaFinal);
//
//            } else {
//                model.addAttribute("listaErrores", errores);
//                model.addAttribute("archivoCorrecto", false);
//
//            }
//
//            //si lista errores diferente de vacio, intentar desplegar lista de errores en carga masiva
//        } else {
//            // excel
//
//            List<Usuarios> usuario = ProcesarExcel(new File(rutaFinal));
//
//            List<ErrorCM> errores = ValidarDatos(usuario);
//
//            if (errores.isEmpty()) {
//
//                model.addAttribute("listaErrores", errores);
//                model.addAttribute("archivoCorrecto", true);
//                session.setAttribute("path", rutaFinal);
//
//            } else {
//
//                model.addAttribute("listaErrores", errores);
//                model.addAttribute("archivoCorrecto", false);
//
//            }
//        }
//        return "CargaMasiva";
//    }
//
//    @GetMapping("cargamasiva/procesar")
//    public String CargaMasiva(HttpSession session) {
//        try {
//
//            String ruta = session.getAttribute("path").toString();
//            List<Usuarios> usuarios;
//
//            if (ruta.split("\\.")[1].equals("txt")) {
//                usuarios = ProcesarTXT(new File(ruta));
//            } else {
//                usuarios = ProcesarExcel(new File(ruta));
//            }
//            for (Usuarios usuario : usuarios) {
//                usuarioDAOImplementation.Add(usuario);
//            }
//            session.removeAttribute("path");
//
//        } catch (Exception ex) {
//            System.out.println(ex.getLocalizedMessage());
//        }
//        return "redirect:/Usuario";
//    }
//
//    private List<Usuarios> ProcesarExcel(File file) {
//
//        List<Usuarios> usuarios = new ArrayList<>();
//
//        try {
//
//            XSSFWorkbook workbook = new XSSFWorkbook(file);
//            Sheet sheet = workbook.getSheetAt(0);
//
//            for (Row row : sheet) {
//
//                Usuarios usuario = new Usuarios();
//
//                usuario.setUsername(row.getCell(0).toString());
//                usuario.setNombre(row.getCell(1).toString());
//                usuario.setApellidoPaterno(row.getCell(2).toString());
//                usuario.setApellidoMaterno(row.getCell(3).toString());
//                usuario.setSexo((row.getCell(4).toString() != null && !row.getCell(4).toString().equals("")) ? row.getCell(4).toString().charAt(0) : ' ');
//                usuario.setEmail(row.getCell(5).toString());
//                usuario.setPassword(row.getCell(6).toString());
//
////                usuario.setFechaNacimiento(
////                        row.getCell(7) == null ? ""
////                        : (row.getCell(7).getCellType() == CellType.NUMERIC
////                        ? (DateUtil.isCellDateFormatted(row.getCell(7))
////                        ? new SimpleDateFormat("yyyy/MM/dd").format(row.getCell(7).getDateCellValue())
////                        : new SimpleDateFormat("yyyy/MM/dd").format(DateUtil.getJavaDate(row.getCell(7).getNumericCellValue())))
////                        : row.getCell(7).getStringCellValue())
////                );
//                usuario.setCurp(row.getCell(8).toString());
//                DataFormatter dataFormatter = new DataFormatter();
//                usuario.setTelefono(row.getCell(9) != null ? dataFormatter.formatCellValue(row.getCell(9)) : "");
//                usuario.setCelular(row.getCell(10) != null ? dataFormatter.formatCellValue(row.getCell(10)) : "");
//
//                usuario.RolML = new RolML();
//                usuario.RolML.setIdRol(row.getCell(11) != null ? (int) row.getCell(11).getNumericCellValue() : 0);
//
//                Direccion direccion = new Direccion();
//                direccion.setCalle(row.getCell(12).toString());
//                direccion.setNumExterior(row.getCell(13).toString());
//                direccion.setNumInterior(row.getCell(14).toString());
//
//                Colonia colonia = new Colonia();
//                colonia.setIdColonia(row.getCell(15) != null ? (int) row.getCell(15).getNumericCellValue() : 0);
//
//                usuarios.add(usuario);
//
//            }
//            return usuarios;
//        } catch (Exception ex) {
//            return null;
//        }
//    }
//
//    private List<Usuarios> ProcesarTXT(File file) {
//
//        try {
//
//            BufferedReader bufferedReader = new BufferedReader(new FileReader(file));
//            String linea = "";
//
//            List<Usuarios> usuarios = new ArrayList<>();
//
//            while ((linea = bufferedReader.readLine()) != null) {
//
//                String[] campos = linea.split("\\|");
//
//                Usuarios usuario = new Usuarios();
//
//                usuario.setUsername(campos[0]);
//                usuario.setNombre(campos[1]);
//                usuario.setApellidoPaterno(campos[2]);
//                usuario.setApellidoMaterno(campos[3]);
//                usuario.setSexo(campos[4].charAt(0));
//                usuario.setEmail(campos[5]);
//                usuario.setPassword(campos[6]);
//
////                usuario.setFechaNacimiento(campos[7]);
//                usuario.setCurp(campos[8]);
//                usuario.setTelefono(campos[9]);
//                usuario.setCelular(campos[10]);
//
//                usuario.RolML = new RolML();
//                usuario.RolML.setIdRol(Integer.parseInt(campos[11]));
//
//                usuario.Direccion = new ArrayList<>(); //instancias lista de direcciones
//                Direccion direccion = new Direccion(); //instancias un modelo direccion
//                direccion.setCalle(campos[12]);
//                direccion.setNumExterior(campos[13]);
//                direccion.setNumInterior(campos[14]);
//                direccion.Colonia = new Colonia();
//                direccion.Colonia.setIdColonia(Integer.parseInt(campos[15]));
//
//                usuario.Direccion.add(direccion); //agregar direccion a la lista de direcciones
//
//                usuarios.add(usuario); // agregar usuario junto direcciones
//
//            }
//            return usuarios;
//        } catch (Exception ex) {
//            System.out.println("error");
//            return null;
//        }
//    }
//
//    private List<ErrorCM> ValidarDatos(List<Usuarios> usuarios) {
//        List<ErrorCM> errores = new ArrayList<>();
//
//        int linea = 1;
//        for (Usuarios usuario : usuarios) {
//
//            if (usuario.getUsername() == null || usuario.getUsername() == "" || !usuario.getUsername().matches("[a-zA-Z]+\\d*")) {
//                ErrorCM errorCM = new ErrorCM(linea, usuario.getUsername(), "El Username tiene un campo erroneo, esta vacio y/o no se puede empezar con numero");
//                errores.add(errorCM);
//            }
//
//            if (usuario.getNombre() == null || usuario.getNombre() == "" || usuario.getNombre().matches(".*\\d.*")) {
//                ErrorCM errorCM = new ErrorCM(linea, usuario.getNombre(), "El nombre tiene un campo erroneo, esta vacio o contiene algun numero");
//                errores.add(errorCM);
//            }
//
//            if (usuario.getApellidoPaterno() == null || usuario.getApellidoPaterno() == "" || usuario.getApellidoPaterno().matches(".*\\d.*")) {
//                ErrorCM errorCM = new ErrorCM(linea, usuario.getApellidoPaterno(), "El apellido paterno ampo erroneo, esta vacio o contiene algun numero");
//                errores.add(errorCM);
//            }
//
//            if (usuario.getApellidoMaterno() == null || usuario.getApellidoMaterno() == "" || usuario.getApellidoMaterno().matches(".*\\d.*")) {
//                ErrorCM errorCM = new ErrorCM(linea, usuario.getApellidoMaterno(), "El apellido materno tiene un campo erroneo, esta vacio o contiene algun numero");
//                errores.add(errorCM);
//            }
//
//            //Faltaaaaa
//            if (String.valueOf(usuario.getSexo()) == null || String.valueOf(usuario.getSexo()) == "" || !String.valueOf(usuario.getSexo()).matches("[MF]")) {
//                // Si el sexo es vacío o no es 'M' ni 'F'
//                ErrorCM errorCM = new ErrorCM(linea, String.valueOf(usuario.getSexo()), "El sexo es un campo erroneo o esta vacio");
//                errores.add(errorCM);
//            }
//
//            //Formato de email
//            if (usuario.getEmail() == null || usuario.getEmail() == "") {
//                ErrorCM errorCM = new ErrorCM(linea, usuario.getEmail(), "El email tiene un campo erroneo, esta vacio o esta mal el formato");
//                errores.add(errorCM);
//            }
//
//            //Requisitos
////            if (usuario.getPassword() == null || usuario.getPassword() == "" || !usuario.getPassword().matches("^(?=.*[A-Z])(?=.*[@#$%^&+=!])(?=.{8,})")) {
////                ErrorCM errorCM = new ErrorCM(linea, usuario.getPassword(), "La password tiene un campo erroneo, esta vacio o no contiene los requisitos(minimo 8 caracteres,un especial,una mayuscula)");
////                errores.add(errorCM);
////            }
//            //Formato de fecha
////            if (usuario.getFechaNacimiento() == null || usuario.getFechaNacimiento() == "" || !usuario.getFechaNacimiento().matches("^\\d{4}/\\d{2}/\\d{2}$")) {
////                ErrorCM errorCM = new ErrorCM(linea, usuario.getFechaNacimiento(), "La Fecha de Nacimiento tiene un campo erroneo, esta vacio o su formato esta mal YYYY/MM/DD");
////                errores.add(errorCM);
////            }
//            //Comparacion con Apellidos Nombre y Fecha
//            if (usuario.getCurp() == null || usuario.getCurp() == "") {
//                ErrorCM errorCM = new ErrorCM(linea, usuario.getCurp(), "La curp tiene un campo erroneo, esta vacio o no tiene relacion con sus datos ya registrados");
//                errores.add(errorCM);
//            }
//
//            //Digitos 10
//            if (usuario.getTelefono() == null || usuario.getTelefono() == "" || usuario.getTelefono().length() <= 10 || !usuario.getTelefono().matches("\\d+")) {
//                ErrorCM errorCM = new ErrorCM(linea, usuario.getTelefono(), "La telefono tiene un campo erroneo, esta vacio o num minimo de 10 digitos");
//                errores.add(errorCM);
//            }
//
//            if (usuario.getCelular() == null || usuario.getCelular() == "" || usuario.getCelular().length() <= 10 || !usuario.getCelular().matches("\\d+")) {
//                ErrorCM errorCM = new ErrorCM(linea, usuario.getCelular(), "El celular tiene un campo erroneo, esta vacio o num minimo de 10 digitos");
//                errores.add(errorCM);
//            }
//
//            if (usuario.getRolML() == null || usuario.getRolML().getIdRol() == 0 || usuario.getRolML().getIdRol() > 4) {
//                ErrorCM errorCM = new ErrorCM(linea, usuario.getTelefono(), "La telefono tiene un campo erroneo, esta vacio o num minimo de 10 digitos");
//                errores.add(errorCM);
//            }
//
//            linea++;
//        }
//        return errores;
//    }
}
