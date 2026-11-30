import java.awt.BorderLayout
import java.awt.Color
import java.awt.Font
import java.awt.event.MouseAdapter
import java.awt.event.MouseEvent
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import java.io.PrintStream
import java.nio.charset.Charset
import java.util.concurrent.LinkedBlockingQueue
import javax.swing.BorderFactory
import javax.swing.JFrame
import javax.swing.JLabel
import javax.swing.JPanel
import javax.swing.JScrollPane
import javax.swing.JTextArea
import javax.swing.JTextField
import javax.swing.SwingUtilities

// [책임] 콘솔 프로그램을 창 안에서 그대로 돌리기 위한 실행기 (발표 시연용).
//         출력창을 만들고 System.in / System.out 을 연결한 뒤 기존 main() 을 그대로 호출한다.
//         업무 코드와 ConsoleUI 는 바꾸지 않는다.
// [담당] 공통 (발표 시연용)
// [협력] main() (Main.kt)
//
// 입력이 들어오는 길은 두 가지다.
//   - 브라우저(CheerpJ, 인자 "web"): 웹페이지의 입력칸이 한 줄마다 /str/line0, /str/line1 ... 파일을 만든다.
//     여기서 그 파일을 차례로 읽는다. 한글 조합 입력은 브라우저 입력칸이 처리한다.
//   - 일반 JVM: 창 아래의 입력칸에서 입력한다.
// 실행: java -cp build/as.jar WebLauncher

object WebLauncher {
    @JvmStatic
    fun main(args: Array<String>) {
        val charset = Charset.defaultCharset()
        val webMode = args.contains("web")

        val output = JTextArea()
        output.isEditable = false
        output.lineWrap = true
        output.font = Font(Font.MONOSPACED, Font.PLAIN, 18)
        output.background = Color(0x13, 0x1B, 0x2C)
        output.foreground = Color(0xE6, 0xEB, 0xF2)

        // 입력 한 줄씩 → (대기열) → System.in
        // 입력한 줄은 프로그램이 실제로 읽는 순간 출력창에 남긴다. 그래서 질문 뒤에 순서대로 보인다.
        val lines = LinkedBlockingQueue<ByteArray>()
        System.setIn(object : InputStream() {
            private var current = ByteArray(0)
            private var pos = 0

            private fun nextLineIfNeeded() {
                if (pos < current.size) return
                current = lines.take()               // 다음 줄이 올 때까지 기다린다
                pos = 0
                val echo = String(current, charset)
                SwingUtilities.invokeLater { output.append(echo) }
            }

            override fun read(): Int {
                nextLineIfNeeded()
                return current[pos++].toInt() and 0xFF
            }

            override fun read(b: ByteArray, off: Int, len: Int): Int {
                if (len == 0) return 0
                nextLineIfNeeded()
                val n = minOf(len, current.size - pos)
                System.arraycopy(current, pos, b, off, n)
                pos += n
                return n
            }

            override fun available(): Int = current.size - pos
        })

        // System.out → 출력창
        val screen = object : OutputStream() {
            private val buffer = ByteArrayOutputStream()
            override fun write(b: Int) { buffer.write(b) }
            override fun flush() {
                val text = String(buffer.toByteArray(), charset)
                buffer.reset()
                if (text.isNotEmpty()) {
                    SwingUtilities.invokeLater {
                        output.append(text)
                        output.caretPosition = output.document.length
                    }
                }
            }
        }
        System.setOut(PrintStream(screen, true, charset.name()))

        val frame = JFrame("A/S 관리 시스템")
        frame.defaultCloseOperation = JFrame.EXIT_ON_CLOSE
        frame.layout = BorderLayout()
        frame.add(JScrollPane(output), BorderLayout.CENTER)

        var focusTarget: JTextField? = null
        if (webMode) {
            // 웹페이지 입력칸이 만든 /str/lineN 파일을 순서대로 읽는다
            Thread {
                var n = 0
                while (true) {
                    val file = File("/str/line$n")
                    if (file.exists()) {
                        val text = String(file.readBytes(), Charsets.UTF_8)
                        lines.put(text.toByteArray(charset))
                        n = n + 1
                    } else {
                        Thread.sleep(80)
                    }
                }
            }.start()
        } else {
            val input = JTextField()
            input.font = Font(Font.MONOSPACED, Font.BOLD, 24)
            input.background = Color(0xFF, 0xF4, 0xD6)
            input.border = BorderFactory.createEmptyBorder(12, 14, 12, 14)
            input.addActionListener {
                lines.put((input.text + "\n").toByteArray(charset))
                input.text = ""
            }
            // 출력 화면을 눌러도 입력칸으로 초점이 가게 한다
            output.isFocusable = false
            output.addMouseListener(object : MouseAdapter() {
                override fun mousePressed(e: MouseEvent) { input.requestFocusInWindow() }
            })
            val label = JLabel("  입력 ▶ ")
            label.font = Font(Font.SANS_SERIF, Font.BOLD, 22)
            val inputRow = JPanel(BorderLayout())
            inputRow.background = Color(0xFF, 0xF4, 0xD6)
            inputRow.add(label, BorderLayout.WEST)
            inputRow.add(input, BorderLayout.CENTER)
            frame.add(inputRow, BorderLayout.SOUTH)
            focusTarget = input
        }

        frame.setSize(1000, 640)
        frame.extendedState = JFrame.MAXIMIZED_BOTH   // 화면을 꽉 채운다
        frame.isVisible = true
        val target = focusTarget
        if (target != null) {
            SwingUtilities.invokeLater { target.requestFocusInWindow() }   // 창이 뜨면 바로 입력칸에 초점
        }

        // 기존 프로그램을 별도 스레드에서 그대로 실행
        Thread {
            main()
            System.out.flush()
        }.start()
    }
}
