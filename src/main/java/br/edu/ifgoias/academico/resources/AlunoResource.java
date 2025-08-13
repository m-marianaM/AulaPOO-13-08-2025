package br.edu.ifgoias.academico.resources;

import br.edu.ifgoias.academico.entities.Aluno;
import br.edu.ifgoias.academico.repositories.AlunoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/alunos")
public class AlunoResource {

	@Autowired
	private AlunoRepository alunoRepository;

	@Autowired
	private br.edu.ifgoias.academico.repositories.CursoRepository cursoRepository;

	@GetMapping
	public List<Aluno> listarTodos() {
		return alunoRepository.findAll();
	}

	@GetMapping("/{id}")
	public ResponseEntity<Aluno> buscarPorId(@PathVariable Integer id) {
		Optional<Aluno> aluno = alunoRepository.findById(id);
		return aluno.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
	}

	@PostMapping
	public Aluno criar(@RequestBody Aluno aluno) {
		return alunoRepository.save(aluno);
	}

	@PutMapping("/{id}")
	public ResponseEntity<Aluno> atualizar(@PathVariable Integer id, @RequestBody Aluno aluno) {
		if (!alunoRepository.existsById(id)) {
			return ResponseEntity.notFound().build();
		}
		aluno.setIdaluno(id);
		Aluno atualizado = alunoRepository.save(aluno);
		return ResponseEntity.ok(atualizado);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deletar(@PathVariable Integer id) {
		if (!alunoRepository.existsById(id)) {
			return ResponseEntity.notFound().build();
		}
		alunoRepository.deleteById(id);
		return ResponseEntity.noContent().build();
	}
	// Retorna os cursos de um aluno
	@GetMapping("/{id}/cursos")
	public ResponseEntity<List<?>> listarCursosDoAluno(@PathVariable Integer id) {
		Optional<Aluno> aluno = alunoRepository.findById(id);
		if (aluno.isPresent()) {
			return ResponseEntity.ok(aluno.get().getCursos());
		} else {
			return ResponseEntity.notFound().build();
		}
	}

	// Adiciona um curso ao aluno
	@PostMapping("/{id}/cursos/{cursoId}")
	public ResponseEntity<Aluno> adicionarCursoAoAluno(@PathVariable Integer id, @PathVariable Integer cursoId) {
		Optional<Aluno> alunoOpt = alunoRepository.findById(id);
		if (alunoOpt.isEmpty()) {
			return ResponseEntity.notFound().build();
		}
		Optional<br.edu.ifgoias.academico.entities.Curso> cursoOpt = cursoRepository.findById(cursoId);
		if (cursoOpt.isEmpty()) {
			return ResponseEntity.badRequest().build();
		}
		br.edu.ifgoias.academico.entities.Aluno aluno = alunoOpt.get();
		br.edu.ifgoias.academico.entities.Curso curso = cursoOpt.get();
		aluno.adicionarCurso(curso);
		alunoRepository.save(aluno);
		return ResponseEntity.ok(aluno);
	}
}
