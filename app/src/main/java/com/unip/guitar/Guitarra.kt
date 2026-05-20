package com.unip.guitar

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.Handler
import android.os.Looper
import android.view.MotionEvent
import android.view.View
import java.util.Random

data class Nota(var y: Float, val coluna: Int, val cor: Int)

class Guitarra (context: Context) : View(context) {
    private val paint = Paint()
    private val random = Random()
    private val notas = mutableListOf<Nota>()

    private var pontos = 0
    private var framesParaNovaNota = 0
    private val cores = intArrayOf(Color.GREEN, Color.RED, Color.YELLOW, Color.BLUE)

    // Configurações
    private val velocidade = 15f // Pixels por frame
    private val margemErro = 150f // Tolerância do toque
    private var linhaDeToque = 0f // Onde os botões ficam

    private val handler = Handler(Looper.getMainLooper())
    private val gameLoop = object : Runnable {
        override fun run() {
            atualizarNotas()
            invalidate() // Redesenha a tela
            handler.postDelayed(this, 20) // ~50 FPS para movimento suave
        }
    }

    init {
        paint.isAntiAlias = true
        handler.post(gameLoop)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        linhaDeToque = h - 300f // Botões fixos perto do rodapé
    }

    private fun atualizarNotas() {
        // 1. Move as notas para baixo
        val iterator = notas.iterator()
        while (iterator.hasNext()) {
            val nota = iterator.next()
            nota.y += velocidade

            // 2. Remove se passar do limite da tela (Errou)
            if (nota.y > height) {
                iterator.remove()
                if (pontos > 0) pontos -= 5 // Penalidade por deixar passar
            }
        }

        // 3. Gerador de notas aleatórias (a cada X frames)
        framesParaNovaNota++
        if (framesParaNovaNota > 30) {
            val col = random.nextInt(4)
            notas.add(Nota(0f, col, cores[col]))
            framesParaNovaNota = 0
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawColor(Color.parseColor("#121212")) // Fundo escuro

        val larguraColuna = width / 4f

        // Desenha os "trilhos" e os botões de alvo
        for (i in 0..3) {
            paint.color = Color.DKGRAY
            paint.strokeWidth = 2f
            canvas.drawLine(i * larguraColuna, 0f, i * larguraColuna, height.toFloat(), paint)

            // Círculo alvo (onde o player deve clicar)
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 8f
            paint.color = cores[i]
            canvas.drawCircle(i * larguraColuna + larguraColuna / 2, linhaDeToque, 70f, paint)
        }

        // Desenha as notas caindo
        paint.style = Paint.Style.FILL
        for (nota in notas) {
            paint.color = nota.cor
            canvas.drawCircle(nota.coluna * larguraColuna + larguraColuna / 2, nota.y, 60f, paint)
        }

        // Desenha o Placar
        paint.color = Color.WHITE
        paint.textSize = 80f
        paint.style = Paint.Style.FILL
        canvas.drawText("Pontos: $pontos", 50f, 120f, paint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_DOWN) {
            val colunaTocada = (event.x / (width / 4f)).toInt()

            // Verifica se há uma nota na coluna certa perto da linha de toque
            val notaClicada = notas.find {
                it.coluna == colunaTocada && Math.abs(it.y - linhaDeToque) < margemErro
            }

            if (notaClicada != null) {
                pontos += 10
                notas.remove(notaClicada)
            }
        }
        return true
    }
}