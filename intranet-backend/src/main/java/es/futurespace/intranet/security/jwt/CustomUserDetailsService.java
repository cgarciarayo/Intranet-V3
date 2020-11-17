package es.futurespace.intranet.security.jwt;

/**
 * CustomUserDetailsService
 * @version 1.0
 * @since 1.0
 *
 */
//@Service
//public class CustomUserDetailsService implements UserDetailsService {

//    @Autowired
//    UsuarioServicio usuarioService;
//
//    @Autowired
//    UsuariosCache cacheUsuarios;
//
//    private PasswordEncoder passwordEncoder;
//
//    @PostConstruct
//    public void init() {
//        this.passwordEncoder = new BCryptPasswordEncoder();
//    }
//
//    @Override
//    public UserDetails loadUserByUsername(String userName) throws UsernameNotFoundException {
//
//        Usuario usuario = usuarioService.recuperarUsuario(userName);
//
//        if (usuario == null) {
//            throw new UsernameNotFoundException(String.format("El usuario %s no existe!.", userName));
//        }
//
//        // Si ha autenticado se mete en cache.
//        cacheUsuarios.putUsuario(userName);
//
//        DatosUsuario usuarioCache = cacheUsuarios.getUsuario(userName);
//
//        List<Rol> roles = usuarioCache.getRoles();
//        String[] arrayRoles = (roles != null && roles.size() > 0) ?
//                                roles.stream().map(Rol::getIdRol).toArray(String[]::new) :
//                                new String[0];
//
//        return new org.springframework.security.core.userdetails.User(
//                usuario.getUsuario(),
//                "", // No se recupera password
//                AuthorityUtils.createAuthorityList(arrayRoles));//
//    }
//}
