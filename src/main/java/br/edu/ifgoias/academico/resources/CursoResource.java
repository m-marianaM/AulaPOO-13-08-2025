	// ...existing code...
package br.edu.ifgoias.academico.resources;

import br.edu.ifgoias.academico.entities.Curso;
import br.edu.ifgoias.academico.entities.Aluno;
import br.edu.ifgoias.academico.repositories.CursoRepository;
import br.edu.ifgoias.academico.repositories.AlunoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/cursos")
public class CursoResource {
	// Remove um aluno do curso
	@DeleteMapping("/{id}/alunos/{alunoId}")
	public ResponseEntity<Curso> removerAlunoDoCurso(@PathVariable Integer id, @PathVariable Integer alunoId) {
		Optional<Curso> cursoOpt = cursoRepository.findById(id);
		if (cursoOpt.isEmpty()) {
			return ResponseEntity.notFound().build();
		}
		Optional<Aluno> alunoOpt = alunoRepository.findById(alunoId);
		if (alunoOpt.isEmpty()) {
			return ResponseEntity.badRequest().build();
		}
		Curso curso = cursoOpt.get();
		Aluno aluno = alunoOpt.get();
		if (curso.getAlunos().contains(aluno)) {
			curso.getAlunos().remove(aluno);
			cursoRepository.save(curso);
			return ResponseEntity.ok(curso);
		} else {
			return ResponseEntity.notFound().build();
		}
	}

	@Autowired
	private CursoRepository cursoRepository;

	@Autowired
	private AlunoRepository alunoRepository;

	@GetMapping
	public List<Curso> listarTodos() {
		return cursoRepository.findAll();
	}

	@GetMapping("/{id}")
	public ResponseEntity<Curso> buscarPorId(@PathVariable Integer id) {
		Optional<Curso> curso = cursoRepository.findById(id);
		return curso.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
	}

	@PostMapping
	public Curso criar(@RequestBody Curso curso) {
		return cursoRepository.save(curso);
	}

	@PutMapping("/{id}")
	public ResponseEntity<Curso> atualizar(@PathVariable Integer id, @RequestBody Curso curso) {
		if (!cursoRepository.existsById(id)) {
			return ResponseEntity.notFound().build();
		}
		curso.setIdcurso(id);
		Curso atualizado = cursoRepository.save(curso);
		return ResponseEntity.ok(atualizado);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deletar(@PathVariable Integer id) {
		if (!cursoRepository.existsById(id)) {
			return ResponseEntity.notFound().build();
		}
		cursoRepository.deleteById(id);
		return ResponseEntity.noContent().build();
	}

	// Retorna os alunos de um curso
	@GetMapping("/{id}/alunos")
	public ResponseEntity<List<Aluno>> listarAlunosDoCurso(@PathVariable Integer id) {
		Optional<Curso> curso = cursoRepository.findById(id);
		if (curso.isPresent()) {
			return ResponseEntity.ok(curso.get().getAlunos());
		} else {
			return ResponseEntity.notFound().build();
		}
	}

	// Adiciona um aluno ao curso
	@PostMapping("/{id}/alunos/{alunoId}")
	public ResponseEntity<Curso> adicionarAlunoAoCurso(@PathVariable Integer id, @PathVariable Integer alunoId) {
		Optional<Curso> cursoOpt = cursoRepository.findById(id);
		if (cursoOpt.isEmpty()) {
			return ResponseEntity.notFound().build();
		}
		Optional<Aluno> alunoOpt = alunoRepository.findById(alunoId);
		if (alunoOpt.isEmpty()) {
			return ResponseEntity.badRequest().build();
		}
		Curso curso = cursoOpt.get();
		Aluno aluno = alunoOpt.get();
		curso.adicionarAluno(aluno);
		cursoRepository.save(curso);
		return ResponseEntity.ok(curso);
	}
	// ...existing code...
}
