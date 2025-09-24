# Aplicação CRUD de Produtos

Esta é uma aplicação completa de CRUD (Create, Read, Update, Delete) para gerenciar entidades "Produto" construída com Spring Boot.

## Funcionalidades

1. **Entidade com Validações**: Entidade Produto com validações para nome, preço e estoque
2. **Consultas Customizadas no Repositório**: Consultas JPA personalizadas para busca e filtragem
3. **Camada de Serviço**: Implementação de regras de negócio
4. **DTOs**: DTOs de entrada e saída para transferência de dados
5. **Endpoints RESTful**: Métodos HTTP padrão para operações CRUD
6. **Paginação e Ordenação**: Suporte para resultados paginados e ordenados
7. **Tratamento Global de Exceções**: Tratamento adequado de erros e formatação de respostas
8. **Segurança com JWT**: Autenticação básica usando tokens JWT
9. **Integração com API Externa**: Conversão de moedas usando API externa

## Endpoints

### Gerenciamento de Produtos
- `GET /api/produtos` - Obter todos os produtos com paginação e filtragem
- `GET /api/produtos/{id}` - Obter um produto específico por ID
- `POST /api/produtos` - Criar um novo produto
- `PUT /api/produtos/{id}` - Atualizar um produto existente
- `DELETE /api/produtos/{id}` - Excluir um produto

### Endpoints de Busca
- `GET /api/produtos/busca/nome/{nome}` - Encontrar produtos por nome
- `GET /api/produtos/busca/preco?minPrice={min}&maxPrice={max}` - Encontrar produtos por faixa de preço
- `GET /api/produtos/estoque-baixo/{threshold}` - Encontrar produtos com estoque baixo
- `GET /api/produtos/valor-total-inventario` - Obter valor total do inventário
- `GET /api/produtos/{id}/preco-convertido?currency={currency}` - Obter produto com preço convertido

### Autenticação
- `POST /authenticate` - Autenticar usuário e obter token JWT

## Configuração e Execução

1. Clone o repositório
2. Certifique-se de ter o Java 17+ e Maven instalados
3. Execute a aplicação com Maven:
   ```bash
   mvn spring-boot:run
   ```
   Ou construa e execute o JAR:
   ```bash
   mvn clean package
   java -jar target/produto-crud-0.0.1-SNAPSHOT.jar
   ```

## Banco de Dados

A aplicação utiliza o banco de dados em memória H2 com as seguintes configurações:
- Usuário padrão: sa
- Senha: (vazia)
- Console H2: http://localhost:8081/h2-console

## Segurança

A aplicação implementa autenticação baseada em JWT. Para acessar endpoints protegidos:
1. Autentique-se no endpoint `/authenticate` para obter um token JWT
2. Inclua o token no cabeçalho de autorização como `Bearer {token}`

## Integração com API Externa

A aplicação se integra com uma API externa de conversão de moedas. O endpoint `/api/produtos/{id}/preco-convertido` permite converter os preços dos produtos para diferentes moedas.

## Regras de Validação

- Nome não pode ser vazio
- Preço deve ser maior que zero
- Estoque deve ser positivo
- Impede estoque negativo através de regras de negócio
- Impede preços muito altos (máximo 999.999,99)
- O comprimento do nome do produto não pode exceder 255 caracteres
- Impede nomes duplicados de produtos

## Testando a API

Exemplos de requisições:

Criar um produto:
```bash
curl -X POST http://localhost:8081/api/produtos \
  -H "Content-Type: application/json" \
  -d '{"nome":"Produto Teste", "preco":25.99, "estoque":100}'
```

Obter todos os produtos com paginação:
```bash
curl -X GET "http://localhost:8081/api/produtos?page=0&size=5&sortBy=nome&direction=asc"
```

Buscar produtos por nome:
```bash
curl -X GET "http://localhost:8081/api/produtos/busca/nome/Teste"
```